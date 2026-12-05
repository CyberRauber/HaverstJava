package com.nexorural.scripting;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Parser {
    private final List<Token> tokens;
    private final List<Ast.Stmt> statements=new ArrayList<>();
    private final Map<String,Ast.Function> functions=new LinkedHashMap<>();
    private int current;
    public Parser(List<Token> tokens){this.tokens=tokens;}
    public Ast.Program parse(){
        if(matchWord("public")&&matchWord("class"))parseClassBody();
        else if(matchWord("class"))parseClassBody();
        else while(!isAtEnd())parseTopLevel();
        return new Ast.Program(statements,functions);
    }
    private void parseClassBody(){consume(Token.Type.IDENTIFIER,"Nome da classe esperado");consume(Token.Type.LEFT_BRACE,"Esperado '{' após a classe");while(!check(Token.Type.RIGHT_BRACE)&&!isAtEnd())parseTopLevel();consume(Token.Type.RIGHT_BRACE,"Esperado '}' ao fechar a classe");if(!isAtEnd())throw error(peek(),"Conteúdo inesperado depois da classe");}
    private void parseTopLevel(){int start=current;while(matchWord("public")||matchWord("private")||matchWord("protected")||matchWord("static")||matchWord("final")){}if(check(Token.Type.IDENTIFIER)&&isType(peek().lexeme())&&checkNext(Token.Type.IDENTIFIER)){
            Token type=advance();Token name=advance();if(match(Token.Type.LEFT_PAREN)){Ast.Function f=parseFunction(name,type);if(functions.putIfAbsent(name.lexeme(),f)!=null)throw error(name,"Método duplicado: "+name.lexeme());return;}}
        current=start;statements.add(statement());}
    private Ast.Function parseFunction(Token name,Token returnType){List<String> params=new ArrayList<>();if(!check(Token.Type.RIGHT_PAREN)){do{consume(Token.Type.IDENTIFIER,"Tipo do parâmetro esperado");if(match(Token.Type.LEFT_BRACKET)){consume(Token.Type.RIGHT_BRACKET,"Esperado ] em array");}Token p=consume(Token.Type.IDENTIFIER,"Nome do parâmetro esperado");params.add(p.lexeme());}while(match(Token.Type.COMMA));}consume(Token.Type.RIGHT_PAREN,"Esperado ')' após parâmetros");Ast.Stmt body=statement();if(!(body instanceof Ast.Block))throw error(name,"O corpo de um método precisa usar chaves");return new Ast.Function(name.lexeme(),params,body,name.line());}
    private Ast.Stmt statement(){if(match(Token.Type.LEFT_BRACE))return block();if(matchWord("if"))return ifStatement(previous());if(matchWord("while"))return whileStatement(previous());if(matchWord("for"))return forStatement(previous());if(matchWord("return"))return returnStatement();if(match(Token.Type.SEMICOLON))return new Ast.ExpressionStmt(new Ast.Literal(null));if(check(Token.Type.IDENTIFIER)&&isType(peek().lexeme())&&checkNext(Token.Type.IDENTIFIER))return variableDeclaration(true);return expressionStatement();}
    private Ast.Stmt block(){List<Ast.Stmt>items=new ArrayList<>();while(!check(Token.Type.RIGHT_BRACE)&&!isAtEnd())items.add(statement());consume(Token.Type.RIGHT_BRACE,"Esperado '}' ao fechar bloco");return new Ast.Block(items);}
    private Ast.Stmt variableDeclaration(boolean withSemicolon){Token type=advance();Token name=consume(Token.Type.IDENTIFIER,"Nome da variável esperado");Ast.Expr init=match(Token.Type.EQUAL)?expression():null;if(withSemicolon)consume(Token.Type.SEMICOLON,"Esperado ';' após declaração");return new Ast.VarDecl(type.lexeme(),name.lexeme(),init,name.line());}
    private Ast.Stmt ifStatement(Token keyword){consume(Token.Type.LEFT_PAREN,"Esperado '(' após if");Ast.Expr condition=expression();consume(Token.Type.RIGHT_PAREN,"Esperado ')' após condição");Ast.Stmt yes=statement();Ast.Stmt no=null;if(matchWord("else")){if(matchWord("if")){Token nested=previous();no=ifStatement(nested);}else no=statement();}return new Ast.IfStmt(condition,yes,no);}
    private Ast.Stmt whileStatement(Token keyword){consume(Token.Type.LEFT_PAREN,"Esperado '(' após while");Ast.Expr condition=expression();consume(Token.Type.RIGHT_PAREN,"Esperado ')' após condição");return new Ast.WhileStmt(condition,statement());}
    private Ast.Stmt forStatement(Token keyword){consume(Token.Type.LEFT_PAREN,"Esperado '(' após for");Ast.Stmt init;if(match(Token.Type.SEMICOLON))init=null;else if(check(Token.Type.IDENTIFIER)&&isType(peek().lexeme())&&checkNext(Token.Type.IDENTIFIER))init=variableDeclaration(false);else init=expressionStatementWithoutSemicolon();consume(Token.Type.SEMICOLON,"Esperado ';' após inicialização do for");Ast.Expr condition=check(Token.Type.SEMICOLON)?null:expression();consume(Token.Type.SEMICOLON,"Esperado ';' após condição do for");Ast.Expr update=check(Token.Type.RIGHT_PAREN)?null:expression();consume(Token.Type.RIGHT_PAREN,"Esperado ')' após for");return new Ast.ForStmt(init,condition,update,statement());}
    private Ast.Stmt returnStatement(){Ast.Expr v=check(Token.Type.SEMICOLON)?null:expression();consume(Token.Type.SEMICOLON,"Esperado ';' após return");return new Ast.ReturnStmt(v);}
    private Ast.Stmt expressionStatement(){Ast.Expr e=expression();consume(Token.Type.SEMICOLON,"Esperado ';' após instrução");return new Ast.ExpressionStmt(e);}
    private Ast.Stmt expressionStatementWithoutSemicolon(){return new Ast.ExpressionStmt(expression());}
    private Ast.Expr expression(){return assignment();}
    private Ast.Expr assignment(){Ast.Expr expr=or();if(match(Token.Type.EQUAL)){Token equals=previous();Ast.Expr value=assignment();if(expr instanceof Ast.Variable v)return new Ast.Assign(v.name,value,equals.line());throw error(equals,"Destino inválido para atribuição");}return expr;}
    private Ast.Expr or(){Ast.Expr e=and();while(match(Token.Type.OR_OR)){Token op=previous();e=new Ast.Binary(e,op.type(),and(),op.line());}return e;}
    private Ast.Expr and(){Ast.Expr e=equality();while(match(Token.Type.AND_AND)){Token op=previous();e=new Ast.Binary(e,op.type(),equality(),op.line());}return e;}
    private Ast.Expr equality(){Ast.Expr e=comparison();while(match(Token.Type.BANG_EQUAL,Token.Type.EQUAL_EQUAL)){Token op=previous();e=new Ast.Binary(e,op.type(),comparison(),op.line());}return e;}
    private Ast.Expr comparison(){Ast.Expr e=term();while(match(Token.Type.GREATER,Token.Type.GREATER_EQUAL,Token.Type.LESS,Token.Type.LESS_EQUAL)){Token op=previous();e=new Ast.Binary(e,op.type(),term(),op.line());}return e;}
    private Ast.Expr term(){Ast.Expr e=factor();while(match(Token.Type.PLUS,Token.Type.MINUS)){Token op=previous();e=new Ast.Binary(e,op.type(),factor(),op.line());}return e;}
    private Ast.Expr factor(){Ast.Expr e=unary();while(match(Token.Type.STAR,Token.Type.SLASH,Token.Type.PERCENT)){Token op=previous();e=new Ast.Binary(e,op.type(),unary(),op.line());}return e;}
    private Ast.Expr unary(){if(match(Token.Type.BANG,Token.Type.MINUS,Token.Type.PLUS)){Token op=previous();return new Ast.Unary(op.type(),unary(),op.line());}return postfix();}
    private Ast.Expr postfix(){Ast.Expr e=call();if(match(Token.Type.PLUS_PLUS,Token.Type.MINUS_MINUS)){Token op=previous();if(e instanceof Ast.Variable v)return new Ast.Postfix(v.name,op.type()==Token.Type.PLUS_PLUS?1:-1,op.line());throw error(op,"++ e -- só podem ser usados em variáveis");}return e;}
    private Ast.Expr call(){Ast.Expr e=primary();while(true){if(match(Token.Type.DOT)){Token member=consume(Token.Type.IDENTIFIER,"Nome de método esperado após '.'");if(match(Token.Type.LEFT_PAREN)){List<Ast.Expr>args=arguments();Token end=consume(Token.Type.RIGHT_PAREN,"Esperado ')' após argumentos");if(e instanceof Ast.Variable root)e=new Ast.Call(root.name,member.lexeme(),args,member.line(),member.column());else throw error(member,"Apenas APIs conhecidas aceitam chamadas por ponto");}else throw error(member,"Esperado '(' após nome do método");}else if(match(Token.Type.LEFT_PAREN)){List<Ast.Expr>args=arguments();Token end=consume(Token.Type.RIGHT_PAREN,"Esperado ')' após argumentos");if(e instanceof Ast.Variable v)e=new Ast.Call(null,v.name,args,v.line,end.column());else throw error(end,"Chamada inválida");}else break;}return e;}
    private List<Ast.Expr> arguments(){List<Ast.Expr>args=new ArrayList<>();if(!check(Token.Type.RIGHT_PAREN)){do{args.add(expression());}while(match(Token.Type.COMMA));}return args;}
    private Ast.Expr primary(){if(match(Token.Type.NUMBER))return new Ast.Literal(previous().literal());if(match(Token.Type.STRING))return new Ast.Literal(previous().literal());if(match(Token.Type.IDENTIFIER)){Token t=previous();if(t.lexeme().equals("true"))return new Ast.Literal(true);if(t.lexeme().equals("false"))return new Ast.Literal(false);if(t.lexeme().equals("null"))return new Ast.Literal(null);return new Ast.Variable(t.lexeme(),t.line());}if(match(Token.Type.LEFT_PAREN)){Ast.Expr e=expression();consume(Token.Type.RIGHT_PAREN,"Esperado ')' após expressão");return e;}throw error(peek(),"Expressão esperada");}
    private boolean isType(String s){return s.equals("int")||s.equals("double")||s.equals("boolean")||s.equals("String")||s.equals("void");}
    private boolean matchWord(String word){if(check(Token.Type.IDENTIFIER)&&peek().lexeme().equals(word)){advance();return true;}return false;}
    private boolean match(Token.Type...types){for(Token.Type t:types)if(check(t)){advance();return true;}return false;}
    private boolean check(Token.Type t){return !isAtEnd()&&peek().type()==t;}
    private boolean checkNext(Token.Type t){return current+1<tokens.size()&&tokens.get(current+1).type()==t;}
    private Token advance(){if(!isAtEnd())current++;return previous();}
    private boolean isAtEnd(){return peek().type()==Token.Type.EOF;}
    private Token peek(){return tokens.get(current);}
    private Token previous(){return tokens.get(current-1);}
    private Token consume(Token.Type type,String message){if(check(type))return advance();throw error(peek(),message);}
    private ScriptException error(Token token,String message){return new ScriptException(message,token.line(),token.column());}
}
