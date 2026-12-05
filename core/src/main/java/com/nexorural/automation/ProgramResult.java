package com.nexorural.automation;
import java.util.List;
public record ProgramResult(boolean success,int instructions,List<String> log,String error,int line,int column){
    public ProgramResult(boolean success,int instructions,List<String>log,String error){this(success,instructions,log,error,0,0);}
}
