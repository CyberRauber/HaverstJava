package com.nexorural.scripting;

import com.nexorural.farm.CropType;
import com.nexorural.inventory.Resource;
import com.nexorural.world.Direction;
import com.nexorural.progression.ProgramFeature;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Static validation pass for names, scopes, call signatures and condition types. */
public final class SemanticAnalyzer {
    private enum Kind { NUMBER, BOOLEAN, STRING, ANY, VOID }
    private final Deque<Map<String,Kind>> scopes=new ArrayDeque<>();
    private final Set<ProgramFeature> unlockedFeatures;
    private Map<String,Ast.Function> functions=Map.of();

    public SemanticAnalyzer() { this(EnumSet.allOf(ProgramFeature.class)); }
    public SemanticAnalyzer(Set<ProgramFeature> unlockedFeatures) {
        this.unlockedFeatures=unlockedFeatures==null?EnumSet.noneOf(ProgramFeature.class):Set.copyOf(unlockedFeatures);
    }
    private void requireFeature(ProgramFeature feature,int line) {
        if(!unlockedFeatures.contains(feature))
            throw error("Comando bloqueado: desbloqueie " + feature.title + " com " + feature.costLabel() + ".",line);
    }
    private static final Set<String> CONSTANTS=new HashSet<>();
    static {
        for(Resource r:Resource.values())CONSTANTS.add(r.name());
        for(CropType c:CropType.values())CONSTANTS.add(c.name());
        for(Direction d:Direction.values())CONSTANTS.add(d.name());
        CONSTANTS.add("NONE");CONSTANTS.add("SOIL");CONSTANTS.add("GRASS");
    }
    public void validate(Ast.Program program){functions=program.functions;if(functions.keySet().stream().anyMatch(name -> !name.equals("main")))requireFeature(ProgramFeature.FUNCTIONS,1);scopes.clear();push();for(Ast.Stmt s:program.statements)check(s);for(Ast.Function f:functions.values()){push();for(String p:f.params)define(p,Kind.ANY,f.line);check(f.body);pop();}pop();}
    private void push(){scopes.push(new HashMap<>());}private void pop(){scopes.pop();}
    private void define(String name,Kind kind,int line){if(scopes.peek().putIfAbsent(name,kind)!=null)throw error("Variável já declarada neste bloco: "+name,line);}
    private Kind resolve(String name,int line){for(Map<String,Kind>s:scopes)if(s.containsKey(name))return s.get(name);if(CONSTANTS.contains(name)||name.equals("true")||name.equals("false"))return Kind.ANY;throw error("Variável não declarada: "+name,line);}
    private void check(Ast.Stmt stmt){
        if(stmt instanceof Ast.Block b){push();for(Ast.Stmt s:b.statements)check(s);pop();}
        else if(stmt instanceof Ast.VarDecl v){requireFeature(ProgramFeature.VARIABLES,v.line);Kind declared=kind(v.type);if(v.initializer!=null){Kind actual=expr(v.initializer);ensureAssignable(declared,actual,v.line); }define(v.name,declared,v.line);}
        else if(stmt instanceof Ast.ExpressionStmt e)expr(e.expression);
        else if(stmt instanceof Ast.IfStmt i){requireFeature(ProgramFeature.CONDITIONS,line(i.condition));ensureBoolean(expr(i.condition),i.condition);check(i.yes);if(i.no!=null)check(i.no);}
        else if(stmt instanceof Ast.WhileStmt w){requireFeature(ProgramFeature.LOOPS,line(w.condition));ensureBoolean(expr(w.condition),w.condition);check(w.body);}
        else if(stmt instanceof Ast.ForStmt f){requireFeature(ProgramFeature.LOOPS,1);push();if(f.initializer!=null)check(f.initializer);if(f.condition!=null)ensureBoolean(expr(f.condition),f.condition);if(f.update!=null)expr(f.update);check(f.body);pop();}
        else if(stmt instanceof Ast.ReturnStmt r){if(r.value!=null)expr(r.value);}
    }
    private Kind expr(Ast.Expr e){
        if(e instanceof Ast.Literal l){Object v=l.value;if(v instanceof Boolean)return Kind.BOOLEAN;if(v instanceof Number)return Kind.NUMBER;if(v instanceof String)return Kind.STRING;return Kind.ANY;}
        if(e instanceof Ast.Variable v)return resolve(v.name,v.line);
        if(e instanceof Ast.Assign a){Kind target=resolve(a.name,a.line),value=expr(a.value);ensureAssignable(target,value,a.line);return target;}
        if(e instanceof Ast.Postfix p){Kind k=resolve(p.name,p.line);if(k!=Kind.NUMBER&&k!=Kind.ANY)throw error("++ e -- só podem alterar variáveis numéricas",p.line);return Kind.NUMBER;}
        if(e instanceof Ast.Unary u){Kind k=expr(u.right);if(u.op==Token.Type.BANG){ensureBoolean(k,u.right);return Kind.BOOLEAN;}ensureNumber(k,u.line);return Kind.NUMBER;}
        if(e instanceof Ast.Binary b){requireFeature(ProgramFeature.OPERATORS,b.line);Kind l=expr(b.left),r=expr(b.right);switch(b.op){
            case AND_AND,OR_OR -> {ensureBoolean(l,b.left);ensureBoolean(r,b.right);return Kind.BOOLEAN;}
            case EQUAL_EQUAL,BANG_EQUAL -> {return Kind.BOOLEAN;}
            case GREATER,GREATER_EQUAL,LESS,LESS_EQUAL -> {ensureNumber(l,b.line);ensureNumber(r,b.line);return Kind.BOOLEAN;}
            case PLUS -> {if(l==Kind.STRING||r==Kind.STRING)return Kind.STRING;ensureNumber(l,b.line);ensureNumber(r,b.line);return Kind.NUMBER;}
            case MINUS,STAR,SLASH,PERCENT -> {ensureNumber(l,b.line);ensureNumber(r,b.line);return Kind.NUMBER;}
            default -> {return Kind.ANY;}
        }}
        if(e instanceof Ast.Call c){for(Ast.Expr arg:c.args)expr(arg);if(c.receiver==null){Ast.Function f=functions.get(c.name);if(f==null)throw error("Método não declarado: "+c.name,c.line);if(f.params.size()!=c.args.size())throw error("Método "+c.name+" espera "+f.params.size()+" argumento(s)",c.line);return Kind.ANY;}return api(c.receiver,c.name,c.args.size(),c.line);}
        return Kind.ANY;
    }
    private Kind api(String receiver,String method,int count,int line){
        if(receiver.equals("drone")) {
            switch(method) {
                case "move" -> requireFeature(ProgramFeature.MOVEMENT,line);
                case "till" -> requireFeature(ProgramFeature.TILLING,line);
                case "plant" -> requireFeature(ProgramFeature.PLANTING,line);
                case "water" -> requireFeature(ProgramFeature.WATERING,line);
                case "canHarvest","getX","getY","getDirection","getWorldSize","getEntityType","getGroundType","getWater","getCompanion","canChop","chop","canGather","gather" -> requireFeature(ProgramFeature.SENSORS,line);
                default -> { }
            }
        }
        if(receiver.equals("mine")) requireFeature(ProgramFeature.MINING,line);
        int expected;Kind result=Kind.ANY;
        switch(receiver){
            case "drone" -> {expected=switch(method){case "move","plant","waitFor"->1;case "till","water","harvest","canHarvest","chop","canChop","gather","canGather","getX","getY","getDirection","getWorldSize","getEntityType","getGroundType","getWater","getCompanion","spawnDrone"->0;default->-1;};result=switch(method){case "move","plant","till","water","harvest","canHarvest","chop","canChop","gather","canGather","getWater","waitFor"->Kind.BOOLEAN;case "getX","getY","spawnDrone"->Kind.NUMBER;case "getDirection","getWorldSize","getEntityType","getGroundType","getCompanion"->Kind.STRING;default->Kind.ANY;};}
            case "inventory" -> {expected=method.equals("getItemCount")?1:-1;result=Kind.NUMBER;}
            case "shop" -> {expected=(method.equals("getCost")||method.equals("trade"))?1:-1;result=method.equals("getCost")?Kind.NUMBER:Kind.BOOLEAN;}
            case "mine" -> {expected=switch(method){case "dig","canMine","getOre","descend","getDepth"->0;default->-1;};result=switch(method){case "dig","canMine","descend"->Kind.BOOLEAN;case "getDepth"->Kind.NUMBER;case "getOre"->Kind.STRING;default->Kind.ANY;};}
            case "game" -> {expected=method.equals("getTickCount")?0:-1;result=Kind.NUMBER;}
            case "console" -> {expected=method.equals("clear")?0:method.equals("log")?1:-1;result=Kind.VOID;}
            default -> throw error("API não autorizada: "+receiver+"."+method,line);
        }
        if(expected<0)throw error("Comando não reconhecido: "+receiver+"."+method,line);
        if(count!=expected)throw error(receiver+"."+method+" espera "+expected+" argumento(s)",line);
        return result;
    }
    private Kind kind(String type){return switch(type){case "int","double"->Kind.NUMBER;case "boolean"->Kind.BOOLEAN;case "String"->Kind.STRING;case "void"->Kind.VOID;default->Kind.ANY;};}
    private void ensureAssignable(Kind target,Kind value,int line){if(target!=Kind.ANY&&value!=Kind.ANY&&target!=value)throw error("Tipo incompatível: não é possível atribuir "+value+" a "+target,line);}
    private void ensureBoolean(Kind k,Ast.Expr at){if(k!=Kind.BOOLEAN&&k!=Kind.ANY)throw error("A condição precisa ser boolean",line(at));}
    private void ensureNumber(Kind k,int line){if(k!=Kind.NUMBER&&k!=Kind.ANY)throw error("Operação matemática exige valores numéricos",line);}
    private int line(Ast.Expr e){if(e instanceof Ast.Variable v)return v.line;if(e instanceof Ast.Call c)return c.line;if(e instanceof Ast.Assign a)return a.line;if(e instanceof Ast.Postfix p)return p.line;if(e instanceof Ast.Binary b)return b.line;if(e instanceof Ast.Unary u)return u.line;return 1;}
    private ScriptException error(String message,int line){return new ScriptException(message,line,1);}
}
