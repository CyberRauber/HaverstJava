package com.nexorural.scripting;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Ast {
    interface Expr { Object eval(RuntimeContext context); }
    interface Stmt { void execute(RuntimeContext context); }
    public static final class Program {
        final List<Stmt> statements;
        final Map<String,Function> functions;
        Program(List<Stmt> statements,Map<String,Function> functions){this.statements=statements;this.functions=functions;}
        public void execute(RuntimeContext context){context.setFunctions(functions);Function main=functions.get("main");if(main!=null)context.callFunction(main,main.params.isEmpty()?List.of():java.util.Collections.singletonList(new String[0]),main.line);else for(Stmt s:statements)s.execute(context);}
    }
    static final class Function {
        final String name;final List<String> params;final Stmt body;final int line;
        Function(String name,List<String> params,Stmt body,int line){this.name=name;this.params=params;this.body=body;this.line=line;}
    }
    static final class Environment {
        final Environment parent;final Map<String,Object> values=new LinkedHashMap<>();
        Environment(Environment parent){this.parent=parent;}
        void define(String n,Object v){if(values.containsKey(n))throw new IllegalStateException("Variável já declarada: "+n);values.put(n,v);}
        Object get(String n){if(values.containsKey(n))return values.get(n);if(parent!=null)return parent.get(n);throw new IllegalArgumentException("Variável não declarada: "+n);}
        void set(String n,Object v){if(values.containsKey(n)){values.put(n,v);return;}if(parent!=null){parent.set(n,v);return;}throw new IllegalArgumentException("Variável não declarada: "+n);}
    }
    static final class Block implements Stmt {
        final List<Stmt> statements;Block(List<Stmt>s){statements=s;}
        public void execute(RuntimeContext c){Environment previous=c.environment;c.environment=new Environment(previous);try{for(Stmt s:statements)s.execute(c);}finally{c.environment=previous;}}
    }
    static final class VarDecl implements Stmt {
        final String type,name;final Expr initializer;final int line;
        VarDecl(String type,String name,Expr init,int line){this.type=type;this.name=name;initializer=init;this.line=line;}
        public void execute(RuntimeContext c){c.tick();Object value=initializer==null?defaultValue(type):initializer.eval(c);c.environment.define(name,coerce(type,value,line));}
        private Object defaultValue(String t){return switch(t){case "int","double"->0.0;case "boolean"->false;case "String"->"";default->null;};}
    }
    static final class ExpressionStmt implements Stmt {final Expr expression;ExpressionStmt(Expr e){expression=e;}public void execute(RuntimeContext c){expression.eval(c);}}
    static final class IfStmt implements Stmt {
        final Expr condition;final Stmt yes,no;IfStmt(Expr c,Stmt y,Stmt n){condition=c;yes=y;no=n;}
        public void execute(RuntimeContext c){c.tick();if(bool(condition.eval(c),"if"))yes.execute(c);else if(no!=null)no.execute(c);}
    }
    static final class WhileStmt implements Stmt {
        final Expr condition;final Stmt body;WhileStmt(Expr c,Stmt b){condition=c;body=b;}
        public void execute(RuntimeContext c){while(bool(condition.eval(c),"while")){c.tick();body.execute(c);}}
    }
    static final class ForStmt implements Stmt {
        final Stmt initializer;final Expr condition,update;final Stmt body;
        ForStmt(Stmt i,Expr c,Expr u,Stmt b){initializer=i;condition=c;update=u;body=b;}
        public void execute(RuntimeContext c){Environment old=c.environment;c.environment=new Environment(old);try{if(initializer!=null)initializer.execute(c);while(condition==null||bool(condition.eval(c),"for")){c.tick();body.execute(c);if(update!=null)update.eval(c);}}finally{c.environment=old;}}
    }
    static final class ReturnStmt implements Stmt {final Expr value;ReturnStmt(Expr e){value=e;}public void execute(RuntimeContext c){c.tick();throw new ReturnSignal(value==null?null:value.eval(c));}}
    static final class Literal implements Expr {final Object value;Literal(Object v){value=v;}public Object eval(RuntimeContext c){c.tick();return value;}}
    static final class Variable implements Expr {final String name;final int line;Variable(String n,int l){name=n;line=l;}public Object eval(RuntimeContext c){c.tick();try{return c.environment.get(name);}catch(IllegalArgumentException e){if(name.equals("true"))return true;if(name.equals("false"))return false;if(name.equals("null"))return null;if(name.equals(name.toUpperCase()))return name;throw c.error(e.getMessage(),line,1);}}}
    static final class Assign implements Expr {final String name;final Expr value;final int line;Assign(String n,Expr v,int l){name=n;value=v;line=l;}public Object eval(RuntimeContext c){c.tick();Object v=value.eval(c);try{c.environment.set(name,v);return v;}catch(IllegalArgumentException e){throw c.error(e.getMessage(),line,1);}}}
    static final class Unary implements Expr {final Token.Type op;final Expr right;final int line;Unary(Token.Type o,Expr r,int l){op=o;right=r;line=l;}public Object eval(RuntimeContext c){c.tick();Object v=right.eval(c);return switch(op){case BANG->!truth(v,line);case MINUS->-number(v,line);case PLUS->number(v,line);default->throw c.error("Operador inválido",line,1);};}}
    static final class Postfix implements Expr {final String name;final int delta,line;Postfix(String n,int d,int l){name=n;delta=d;line=l;}public Object eval(RuntimeContext c){c.tick();Object old;try{old=c.environment.get(name);}catch(Exception e){throw c.error("Variável não declarada: "+name,line,1);}double next=number(old,line)+delta;c.environment.set(name,next);return old;}}
    static final class Binary implements Expr {
        final Expr left,right;final Token.Type op;final int line;Binary(Expr l,Token.Type o,Expr r,int ln){left=l;op=o;right=r;line=ln;}
        public Object eval(RuntimeContext c){c.tick();Object a=left.eval(c);if(op==Token.Type.AND_AND&&!truth(a,line))return false;if(op==Token.Type.OR_OR&&truth(a,line))return true;Object b=right.eval(c);
            return switch(op){case PLUS->(a instanceof String||b instanceof String)?string(a)+string(b):number(a,line)+number(b,line);case MINUS->number(a,line)-number(b,line);case STAR->number(a,line)*number(b,line);case SLASH->{double d=number(b,line);if(d==0)throw c.error("Divisão por zero",line,1);yield number(a,line)/d;}case PERCENT->{double d=number(b,line);if(d==0)throw c.error("Resto por zero",line,1);yield number(a,line)%d;}
                case GREATER->number(a,line)>number(b,line);case GREATER_EQUAL->number(a,line)>=number(b,line);case LESS->number(a,line)<number(b,line);case LESS_EQUAL->number(a,line)<=number(b,line);
                case EQUAL_EQUAL->equal(a,b);case BANG_EQUAL->!equal(a,b);case AND_AND->truth(b,line);case OR_OR->truth(b,line);default->throw c.error("Operador inválido",line,1);};}
    }
    static final class Call implements Expr {
        final String receiver,name;final List<Expr> args;final int line,column;
        Call(String receiver,String name,List<Expr>args,int line,int col){this.receiver=receiver;this.name=name;this.args=args;this.line=line;this.column=col;}
        public Object eval(RuntimeContext c){c.tick();java.util.ArrayList<Object> values=new java.util.ArrayList<>();for(Expr e:args)values.add(e.eval(c));if(receiver==null){Function f=c.function(name);if(f==null)throw c.error("Método não declarado: "+name,line,column);return c.callFunction(f,values,line);}return c.callApi(receiver,name,values,line,column);}
    }
    static final class ReturnSignal extends RuntimeException {private static final long serialVersionUID=1L;final transient Object value;ReturnSignal(Object v){super(null,null,false,false);value=v;}}
    static Object coerce(String type,Object value,int line){try{return switch(type){case "int"->{double n=number(value,line);if(n!=Math.rint(n))throw new IllegalArgumentException("int aceita apenas números inteiros");yield n;}case "double"->number(value,line);case "boolean"->{if(!(value instanceof Boolean))throw new IllegalArgumentException("boolean exige true ou false");yield value;}case "String"->string(value);default->value;};}catch(IllegalArgumentException e){throw new ScriptException(e.getMessage(),line,1);}}
    static boolean bool(Object value,String where){if(value instanceof Boolean b)return b;throw new IllegalArgumentException("A condição de "+where+" precisa ser boolean");}
    static boolean truth(Object value,int line){if(value instanceof Boolean b)return b;throw new IllegalArgumentException("Condição precisa ser boolean na linha "+line);}
    static double number(Object value,int line){if(value instanceof Number n)return n.doubleValue();throw new IllegalArgumentException("Era esperado um número na linha "+line);}
    static boolean equal(Object a,Object b){if(a instanceof Number x&&b instanceof Number y)return Double.compare(x.doubleValue(),y.doubleValue())==0;return java.util.Objects.equals(a,b);}
    static String string(Object v){if(v==null)return "null";if(v instanceof Double d&&d==Math.rint(d))return Long.toString(d.longValue());return String.valueOf(v);}
}
