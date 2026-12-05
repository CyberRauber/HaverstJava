package com.nexorural.scripting;

public record Token(Type type, String lexeme, Object literal, int line, int column) {
    public enum Type { IDENTIFIER, NUMBER, STRING, LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE,
        LEFT_BRACKET, RIGHT_BRACKET, COMMA, SEMICOLON, DOT, PLUS, MINUS, STAR, SLASH, PERCENT,
        BANG, EQUAL, LESS, GREATER, BANG_EQUAL, EQUAL_EQUAL, LESS_EQUAL, GREATER_EQUAL,
        AND_AND, OR_OR, PLUS_PLUS, MINUS_MINUS, EOF }
}
