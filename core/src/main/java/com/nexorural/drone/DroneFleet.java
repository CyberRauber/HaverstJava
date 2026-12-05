package com.nexorural.drone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Up to four independently positioned/programmed drones sharing the farm inventory. */
public final class DroneFleet {
    public static final class Drone {
        public final int id;
        public String name;
        public String program;
        public String status="Pronto";
        public Drone(int id){this.id=id;this.name="Drone "+String.format("%02d",id);this.program=id==1?"drone.till();":"// Configure uma rotina para este drone";}
    }
    private final List<Drone> drones=new ArrayList<>();
    private int maxDrones=1;
    private int activeId=1;
    public DroneFleet(){drones.add(new Drone(1));}
    public Drone spawn(){if(drones.size()>=maxDrones)return null;Drone d=new Drone(drones.size()+1);drones.add(d);return d;}
    public void removeLast(){if(drones.size()<=1)return;drones.remove(drones.size()-1);if(activeId>drones.size())activeId=drones.size();}
    public Drone get(int id){if(id<1||id>drones.size())return null;return drones.get(id-1);}
    public Drone active(){return get(activeId);}
    public boolean select(int id){if(get(id)==null)return false;activeId=id;return true;}
    public int activeId(){return activeId;}
    public int selectNext(){activeId=activeId%drones.size()+1;return activeId;}
    public List<Drone> all(){return Collections.unmodifiableList(drones);}
    public int size(){return drones.size();}
    public void setMaxDrones(int max){if(max<1||max>4)throw new IllegalArgumentException("Limite de drones inválido");maxDrones=max;}
    public int maxDrones(){return maxDrones;}
    public void restorePrograms(List<String> programs){if(programs==null)return;drones.clear();for(int i=0;i<Math.min(maxDrones,Math.max(1,programs.size()));i++){Drone d=new Drone(i+1);if(programs.get(i)!=null)d.program=programs.get(i);drones.add(d);}activeId=Math.min(activeId,drones.size());}
    public void restorePrograms(String[] programs){restorePrograms(programs==null?null:java.util.Arrays.asList(programs));}
}
