package com.nexorural.automation;

import com.nexorural.drone.DroneFleet;
import com.nexorural.gameplay.Shop;
import com.nexorural.inventory.Inventory;
import com.nexorural.mining.MineWorld;
import com.nexorural.scripting.Lexer;
import com.nexorural.scripting.Parser;
import com.nexorural.scripting.RuntimeContext;
import com.nexorural.scripting.ScriptException;
import com.nexorural.scripting.SemanticAnalyzer;
import com.nexorural.world.FarmWorld;
import com.nexorural.progression.ProgramFeature;
import java.util.Set;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Safe interpreter for a documented Java-like subset; it never invokes the JVM compiler. */
public final class DroneProgram {
    private final int instructionLimit;
    private final long timeLimitMs;
    public DroneProgram(){this(20_000,250);}
    public DroneProgram(int instructionLimit){this(instructionLimit,250);}
    public DroneProgram(int instructionLimit,long timeLimitMs){if(instructionLimit<1||timeLimitMs<1)throw new IllegalArgumentException("Limites inválidos");this.instructionLimit=instructionLimit;this.timeLimitMs=timeLimitMs;}
    public ProgramResult run(String source,FarmWorld world){Inventory inventory=world.getInventory();return run(source,world,null,inventory,new Shop(inventory),new DroneFleet(),new AtomicBoolean(false));}
    public ProgramResult run(String source,FarmWorld world,MineWorld mine,Inventory inventory,Shop shop,DroneFleet fleet,AtomicBoolean cancelled){
        return run(source,world,mine,inventory,shop,fleet,EnumSet.allOf(ProgramFeature.class),0,cancelled);
    }
    public ProgramResult run(String source,FarmWorld world,MineWorld mine,Inventory inventory,Shop shop,DroneFleet fleet,Set<ProgramFeature> unlockedFeatures,long stepDelayMs,AtomicBoolean cancelled){
        RuntimeContext context=null;
        try{
            if(source==null)source="";
            if(source.length()>65_536)throw new ScriptException("Programa excede o limite de 65.536 caracteres",1,1);
            var tokens=new Lexer(source).scan();var program=new Parser(tokens).parse();new SemanticAnalyzer(unlockedFeatures).validate(program);
            context=new RuntimeContext(world,mine,inventory,shop,fleet,instructionLimit,timeLimitMs,cancelled,stepDelayMs);
            program.execute(context);return new ProgramResult(true,context.instructions(),context.log(),null,0,0);
        }catch(ScriptException ex){return new ProgramResult(false,context==null?0:context.instructions(),context==null?List.of():context.log(),ex.getMessage(),ex.line(),ex.column());}
        catch(RuntimeException ex){return new ProgramResult(false,context==null?0:context.instructions(),context==null?List.of():context.log(),ex.getMessage()==null?"Erro de execução":ex.getMessage(),0,0);}
    }
}
