package com.nexorural.scripting;

import com.nexorural.drone.DroneFleet;
import com.nexorural.farm.CropType;
import com.nexorural.gameplay.Shop;
import com.nexorural.inventory.Inventory;
import com.nexorural.inventory.Resource;
import com.nexorural.mining.MineWorld;
import com.nexorural.mining.OreType;
import com.nexorural.world.Direction;
import com.nexorural.world.FarmWorld;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public final class RuntimeContext {
    Ast.Environment environment=new Ast.Environment(null);
    private Map<String,Ast.Function> functions=Map.of();
    private final FarmWorld world;private final MineWorld mine;private final Inventory inventory;private final Shop shop;private final DroneFleet fleet;
    private final List<String> log=new ArrayList<>();private final int limit;private final long deadline;private final AtomicBoolean cancelled;private final long stepDelayMs;
    private int instructions,callDepth;
    public RuntimeContext(FarmWorld world,MineWorld mine,Inventory inventory,Shop shop,DroneFleet fleet,int limit,long timeLimitMs,AtomicBoolean cancelled,long stepDelayMs){
        this.world=world;this.mine=mine;this.inventory=inventory;this.shop=shop;this.fleet=fleet;this.limit=limit;this.deadline=System.nanoTime()+timeLimitMs*1_000_000L;this.cancelled=cancelled==null?new AtomicBoolean(false):cancelled;this.stepDelayMs=Math.max(0,stepDelayMs);
    }
    void setFunctions(Map<String,Ast.Function> f){functions=new HashMap<>(f);}
    Ast.Function function(String name){return functions.get(name);}
    public void tick(){instructions++;if(instructions>limit)throw error("Limite de instruções excedido ("+limit+")",1,1);if(cancelled.get())throw error("Execução interrompida pelo jogador",1,1);if(System.nanoTime()>deadline)throw error("Tempo máximo de execução excedido",1,1);}
    public ScriptException error(String message,int line,int column){return new ScriptException(message,line,column);}
    Object callFunction(Ast.Function function,List<Object> args,int line){
        if(callDepth>=16)throw error("Limite de chamadas recursivas excedido",line,1);
        if(args.size()!=function.params.size())throw error("Método "+function.name+" espera "+function.params.size()+" argumento(s)",line,1);
        Ast.Environment previous=environment;environment=new Ast.Environment(previous);callDepth++;
        try{for(int i=0;i<args.size();i++)environment.define(function.params.get(i),args.get(i));try{function.body.execute(this);}catch(Ast.ReturnSignal r){return r.value;}return null;}
        finally{environment=previous;callDepth--;}
    }
    Object callApi(String receiver,String method,List<Object> args,int line,int column){
        try{Object result=switch(receiver){
            case "drone" -> drone(method,args);
            case "inventory" -> {requireCount(method,args,1,line);yield inventory.getItemCount(asName(args.get(0)));}
            case "shop" -> shop(method,args,line);
            case "mine" -> mine(method,args,line);
            case "game" -> {requireCount(method,args,0,line);if(!method.equals("getTickCount"))throw new IllegalArgumentException("API game."+method+" não existe");yield (double)world.getTicks();}
            case "console" -> console(method,args);
            default -> throw new IllegalArgumentException("API não autorizada: "+receiver+"."+method);
        };
        if(stepDelayMs>0 && receiver.equals("drone")) {
            try { Thread.sleep(stepDelayMs); }
            catch(InterruptedException ex) { Thread.currentThread().interrupt(); throw error("Execução interrompida",line,column); }
        }
        return result;
        }catch(IllegalArgumentException ex){throw error(ex.getMessage(),line,column);}catch(ArithmeticException ex){throw error("Cálculo fora do limite",line,column);}
    }
    private Object drone(String method,List<Object>a){switch(method){
        case "move":need(a,1);try{return world.move(fleet.activeId(),Direction.valueOf(asName(a.get(0))));}catch(RuntimeException e){throw new IllegalArgumentException("Direção inválida");}
        case "till":need(a,0);return world.till(fleet.activeId());case "water":need(a,0);return world.water(fleet.activeId());case "harvest":need(a,0);return world.harvest(fleet.activeId());case "canHarvest":need(a,0);return world.canHarvest(fleet.activeId());case "chop":need(a,0);return world.chop(fleet.activeId());case "canChop":need(a,0);return world.canChop(fleet.activeId());case "gather":need(a,0);return world.gather(fleet.activeId());case "canGather":need(a,0);return world.canGather(fleet.activeId());
        case "plant":need(a,1);try{return world.plant(fleet.activeId(),CropType.valueOf(asName(a.get(0))));}catch(RuntimeException e){throw new IllegalArgumentException("Planta inválida ou bloqueada: "+asName(a.get(0)));}
        case "getX":need(a,0);return (double)world.getX(fleet.activeId());case "getY":need(a,0);return (double)world.getY(fleet.activeId());case "getDirection":need(a,0);return world.getDirection(fleet.activeId()).name();
        case "getWorldSize":need(a,0);return world.getWidth()+"x"+world.getHeight();case "getEntityType":need(a,0);var currentTile=world.tileAt(world.getX(fleet.activeId()),world.getY(fleet.activeId()));if(currentTile.getCrop()!=null)return currentTile.getCrop().name();var node=world.nodeAtDrone(fleet.activeId());return node==null?"NONE":node.name();
        case "getGroundType":need(a,0);return world.tileAt(world.getX(fleet.activeId()),world.getY(fleet.activeId())).isTilled()?"SOIL":"GRASS";case "getWater":need(a,0);return world.tileAt(world.getX(fleet.activeId()),world.getY(fleet.activeId())).isWatered();
        case "getCompanion":need(a,0);return fleet.size()>1?"DRONE_"+(fleet.size()-1):"NONE";
        case "spawnDrone":need(a,0);DroneFleet.Drone d=fleet.spawn();if(d==null)throw new IllegalArgumentException("Limite de drones atingido ou oficina não desbloqueada");int worldId=world.spawnDrone();if(worldId<0){fleet.removeLast();throw new IllegalArgumentException("Não há espaço livre para outro drone");}return (double)d.id;
        case "waitFor":need(a,1);return a.get(0) instanceof Boolean b&&b;
        default:throw new IllegalArgumentException("Comando drone."+method+" não existe");
    }}
    private Object shop(String method,List<Object>a,int line){need(a,1);Resource item=resource(a.get(0));if(method.equals("getCost"))return (double)shop.getCost(item);if(method.equals("trade"))return shop.trade(item);throw new IllegalArgumentException("Comando shop."+method+" não existe");}
    private Object mine(String method,List<Object>a,int line){switch(method){case "dig":need(a,0);return mine!=null&&mine.dig();case "canMine":need(a,0);return mine!=null&&mine.canMine();case "getOre":need(a,0);OreType ore=mine==null?null:mine.currentOre();return ore==null?"NONE":ore.name();case "descend":need(a,0);return mine!=null&&mine.descend();case "getDepth":need(a,0);return mine==null?0.0:(double)mine.depth();default:throw new IllegalArgumentException("Comando mine."+method+" não existe");}}
    private Object console(String method,List<Object>a){if(method.equals("clear")){need(a,0);log.clear();return null;}if(method.equals("log")){if(a.size()!=1)throw new IllegalArgumentException("console.log aceita um argumento");log.add(Ast.string(a.get(0)));return null;}throw new IllegalArgumentException("Comando console."+method+" não existe");}
    private void requireCount(String method,List<Object>a,int n,int line){if(!method.equals("getItemCount"))throw new IllegalArgumentException("API inventory."+method+" não existe");need(a,n);}
    private void need(List<Object>a,int n){if(a.size()!=n)throw new IllegalArgumentException("Quantidade de argumentos incorreta");}
    private Resource resource(Object value){try{return Resource.valueOf(asName(value));}catch(RuntimeException ex){throw new IllegalArgumentException("Recurso desconhecido: "+value);}}
    private String asName(Object v){if(v instanceof String s)return s;if(v instanceof Number)return Ast.string(v);return String.valueOf(v);}
    public List<String> log(){return List.copyOf(log);}public int instructions(){return instructions;}
}
