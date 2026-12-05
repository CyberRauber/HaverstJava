package com.nexorural.scripting;

public final class ScriptException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final int line, column;
    public ScriptException(String message, int line, int column) { super(message); this.line=line; this.column=column; }
    public int line(){return line;} public int column(){return column;}
}
