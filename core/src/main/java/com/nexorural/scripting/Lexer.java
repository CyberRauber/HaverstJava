package com.nexorural.scripting;

import java.util.ArrayList;
import java.util.List;

public final class Lexer {
    private final String source;
    private final List<Token> tokens=new ArrayList<>();
    private int start,current,line=1,column=1,startColumn=1;
    public Lexer(String source){this.source=source==null?"":source;}
    public List<Token> scan(){while(!atEnd()){start=current;startColumn=column;scanToken();}tokens.add(new Token(Token.Type.EOF,"",null,line,column));return tokens;}
    private boolean atEnd(){return current>=source.length();}
    private char advance(){char c=source.charAt(current++);column++;return c;}
    private boolean match(char expected){if(atEnd()||source.charAt(current)!=expected)return false;advance();return true;}
    private char peek(){return atEnd()?'\0':source.charAt(current);}
    private char peekNext(){return current+1>=source.length()?'\0':source.charAt(current+1);}
    private void add(Token.Type type){tokens.add(new Token(type,source.substring(start,current),null,line,startColumn));}
    private void scanToken(){char c=advance();switch(c){
        case '(':add(Token.Type.LEFT_PAREN);break;case ')':add(Token.Type.RIGHT_PAREN);break;
        case '{':add(Token.Type.LEFT_BRACE);break;case '}':add(Token.Type.RIGHT_BRACE);break;
        case '[':add(Token.Type.LEFT_BRACKET);break;case ']':add(Token.Type.RIGHT_BRACKET);break;
        case ',':add(Token.Type.COMMA);break;case ';':add(Token.Type.SEMICOLON);break;case '.':add(Token.Type.DOT);break;
        case '+':add(match('+')?Token.Type.PLUS_PLUS:Token.Type.PLUS);break;
        case '-':add(match('-')?Token.Type.MINUS_MINUS:Token.Type.MINUS);break;
        case '*':add(Token.Type.STAR);break;case '%':add(Token.Type.PERCENT);break;
        case '!':add(match('=')?Token.Type.BANG_EQUAL:Token.Type.BANG);break;
        case '=':add(match('=')?Token.Type.EQUAL_EQUAL:Token.Type.EQUAL);break;
        case '<':add(match('=')?Token.Type.LESS_EQUAL:Token.Type.LESS);break;
        case '>':add(match('=')?Token.Type.GREATER_EQUAL:Token.Type.GREATER);break;
        case '&':if(match('&'))add(Token.Type.AND_AND);else throw error("Use && para comparação lógica");break;
        case '|':if(match('|'))add(Token.Type.OR_OR);else throw error("Use || para comparação lógica");break;
        case '/':if(match('/')){while(peek()!='\n'&&!atEnd())advance();}else if(match('*')){blockComment();}else add(Token.Type.SLASH);break;
        case ' ':case '\r':case '\t':break;
        case '\n':line++;column=1;break;
        case '"':string();break;
        default:if(Character.isDigit(c))number();else if(Character.isJavaIdentifierStart(c))identifier();else throw error("Caractere inesperado: '"+c+"'");
    }}
    private void blockComment(){while(!(peek()=='*'&&peekNext()=='/')&&!atEnd()){if(advance()=='\n'){line++;column=1;}}if(atEnd())throw error("Comentário /* sem fechamento */");advance();advance();}
    private void string(){StringBuilder b=new StringBuilder();while(peek()!='"'&&!atEnd()){char c=advance();if(c=='\n'){line++;column=1;}if(c=='\\'&&!atEnd()){char e=advance();switch(e){case 'n':b.append('\n');break;case 't':b.append('\t');break;case '"':b.append('"');break;case '\\':b.append('\\');break;default:throw error("Escape inválido: \\"+e);}}else b.append(c);}if(atEnd())throw error("Texto sem aspas de fechamento");advance();tokens.add(new Token(Token.Type.STRING,source.substring(start,current),b.toString(),line,startColumn));}
    private void number(){while(Character.isDigit(peek()))advance();if(peek()=='.'&&Character.isDigit(peekNext())){advance();while(Character.isDigit(peek()))advance();}String raw=source.substring(start,current);tokens.add(new Token(Token.Type.NUMBER,raw,Double.parseDouble(raw),line,startColumn));}
    private void identifier(){while(Character.isJavaIdentifierPart(peek()))advance();String value=source.substring(start,current);tokens.add(new Token(Token.Type.IDENTIFIER,value,value,line,startColumn));}
    private ScriptException error(String message){return new ScriptException(message,line,startColumn);}
}
