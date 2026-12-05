package com.nexorural;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.files.FileHandle;
import com.nexorural.automation.ProgramResult;
import com.nexorural.farm.CropType;
import com.nexorural.gameplay.GameSession;
import com.nexorural.inventory.Resource;
import com.nexorural.mining.OreType;
import com.nexorural.progression.LearningMission;
import com.nexorural.progression.Achievement;
import com.nexorural.progression.ProgramFeature;
import com.nexorural.save.GameSave;
import com.nexorural.save.SaveService;
import com.nexorural.technology.Technology;
import com.nexorural.world.Direction;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/** Mobile-first playable front end. All game rules live in GameSession and plain Java models. */
public final class NexoRuralGame extends ApplicationAdapter {
    private enum Screen { MENU, FARM, EDITOR, INVENTORY, MINE, TECH, LESSON, DOCS, STATS }
    private static final float VW=480, VH=800;
    private static final Color BG=new Color(.945f,.937f,.88f,1),PANEL=new Color(1f,.995f,.965f,1),FOREST=new Color(.15f,.29f,.23f,1),LEAF=new Color(.43f,.60f,.37f,1),SOIL=new Color(.66f,.45f,.30f,1),GOLD=new Color(.91f,.74f,.39f,1),MUTED=new Color(.45f,.51f,.46f,1),INK=new Color(.14f,.22f,.18f,1),WATER=new Color(.35f,.63f,.62f,1),DARK=new Color(.055f,.10f,.075f,1),RED=new Color(.72f,.27f,.22f,1);
    private final List<UiButton> buttons=new ArrayList<>();
    private SpriteBatch batch;private ShapeRenderer shapes;private BitmapFont font;private OrthographicCamera camera;private ExtendViewport viewport;private final Map<String,Texture> sprites=new HashMap<>();
    private SaveService saves;private GameSession game;private Screen screen=Screen.MENU;private Music music;private final Map<String,Sound> sounds=new HashMap<>();private Preferences preferences;private boolean audioEnabled=true;
    private int selectedX,selectedY,editorCursor;private CropType selectedCrop=CropType.WHEAT;private boolean editorActive;private boolean dirty;private float autosaveTimer;private boolean farmResearchTab;private volatile boolean programRunning;private AtomicBoolean executionCancelled=new AtomicBoolean(false);
    private String status="Bem-vindo à sua fazenda!";private String console="Pronto para programar.";

    @Override public void create(){
        batch=new SpriteBatch();shapes=new ShapeRenderer();font=new BitmapFont();font.getData().setScale(1.05f);loadSprites();loadAudio();
        camera=new OrthographicCamera();viewport=new ExtendViewport(VW,VH,camera);viewport.apply();camera.position.set(VW/2,VH/2,0);camera.update();
        saves=new SaveService();game=new GameSession();try{GameSave data=saves.load();if(data!=null){game.restore(data);selectedX=game.farm().getX(game.activeDroneId());selectedY=game.farm().getY(game.activeDroneId());}}catch(RuntimeException ex){status="Save inválido; uma fazenda nova foi iniciada.";game.reset();}
        Gdx.input.setInputProcessor(new InputAdapter(){
            @Override public boolean touchDown(int sx,int sy,int pointer,int button){Vector3 p=new Vector3(sx,sy,0);viewport.unproject(p);p.y+=(viewport.getWorldHeight()-VH)/2f;handleTouch(p.x,p.y);return true;}
            @Override public boolean keyDown(int key){
                if(screen==Screen.EDITOR&&editorActive){if(key==Input.Keys.ENTER||key==Input.Keys.NUMPAD_ENTER){insertIndentedNewLine();return true;}if(key==Input.Keys.BACKSPACE){backspace();return true;}if(key==Input.Keys.LEFT){editorCursor=Math.max(0,editorCursor-1);return true;}if(key==Input.Keys.RIGHT){editorCursor=Math.min(game.program().length(),editorCursor+1);return true;}if(key==Input.Keys.HOME){editorCursor=game.program().lastIndexOf("\n",Math.max(0,editorCursor-1))+1;return true;}if(key==Input.Keys.END){int e=game.program().indexOf("\n",editorCursor);editorCursor=e<0?game.program().length():e;return true;}if(key==Input.Keys.ESCAPE||key==Input.Keys.BACK){editorActive=false;Gdx.input.setOnscreenKeyboardVisible(false);return true;}return false;}
                if(key==Input.Keys.ESCAPE||key==Input.Keys.BACK){screen=Screen.FARM;return true;}return false;
            }
            @Override public boolean keyTyped(char character){if(screen==Screen.EDITOR&&editorActive){if(character>=32&&character!=127)insertText(String.valueOf(character));return true;}return false;}
        });
    }
    @Override public void resize(int width,int height){viewport.update(width,height,true);camera.position.set(VW/2,VH/2,0);camera.update();}
    @Override public void render(){
        if(dirty){autosaveTimer+=Gdx.graphics.getDeltaTime();if(autosaveTimer>=2.5f)save();}
        ScreenUtils.clear(BG);viewport.apply();batch.setProjectionMatrix(camera.combined);shapes.setProjectionMatrix(camera.combined);
        buttons.clear();shapes.begin(ShapeRenderer.ShapeType.Filled);
        switch(screen){case MENU->drawMenuShapes();case FARM->drawFarmShapes();case EDITOR->drawEditorShapes();case INVENTORY->drawInventoryShapes();case MINE->drawMineShapes();case TECH->drawTechShapes();case LESSON->drawLessonShapes();case DOCS->drawDocsShapes();case STATS->drawStatsShapes();}
        shapes.end();drawSpriteLayer();batch.begin();font.setColor(INK);
        switch(screen){case MENU->drawMenuText();case FARM->drawFarmText();case EDITOR->drawEditorText();case INVENTORY->drawInventoryText();case MINE->drawMineText();case TECH->drawTechText();case LESSON->drawLessonText();case DOCS->drawDocsText();case STATS->drawStatsText();}
        drawButtonLabels();batch.end();
    }
    private void loadSprites(){
        String[] names={"drone","wheat","carrot","pumpkin","sunflower","cactus","mushroom","tree","barn","silo","tilled_soil","grass","pond","stone","copper","crystal"};
        for(String name:names){try{FileHandle file=Gdx.files.internal("sprites/"+name+".png");if(file.exists()){Texture t=new Texture(file);t.setFilter(Texture.TextureFilter.Nearest,Texture.TextureFilter.Nearest);sprites.put(name,t);}}catch(RuntimeException ignored){/* vector fallback remains playable */}}
    }
    private void loadAudio(){
        try{
            preferences=Gdx.app.getPreferences("NexoRuralSettings");audioEnabled=preferences.getBoolean("audioEnabled",true);
            music=Gdx.audio.newMusic(Gdx.files.internal("audio/ambient_farm.wav"));music.setLooping(true);music.setVolume(.20f);
            sounds.put("button",Gdx.audio.newSound(Gdx.files.internal("audio/button.wav")));
            sounds.put("harvest",Gdx.audio.newSound(Gdx.files.internal("audio/harvest.wav")));
            sounds.put("unlock",Gdx.audio.newSound(Gdx.files.internal("audio/unlock.wav")));
            if(audioEnabled)music.play();
        }catch(RuntimeException ignored){audioEnabled=false;}
    }
    private void playSound(String name){if(!audioEnabled)return;Sound sound=sounds.get(name);if(sound!=null)try{sound.play(.45f);}catch(RuntimeException ignored){}}
    private void toggleAudio(){audioEnabled=!audioEnabled;if(preferences!=null){preferences.putBoolean("audioEnabled",audioEnabled);preferences.flush();}if(music!=null){if(audioEnabled)music.play();else music.pause();}}

    private void drawSpriteLayer(){
        if(sprites.isEmpty())return;batch.begin();
        if(screen==Screen.MENU){drawSprite("barn",42,472,112,112);drawSprite("tree",325,470,100,100);drawSprite("drone",162,575,156,128);}
        else if(screen==Screen.FARM){
            float cell=farmCell(),startX=farmStartX(),startY=farmStartY();
            for(int y=0;y<game.farm().getHeight();y++)for(int x=0;x<game.farm().getWidth();x++){
                var tile=game.farm().tileAt(x,y);float px=startX+x*cell,py=startY+(game.farm().getHeight()-1-y)*cell;
                drawSprite(tile.isTilled()||!tile.isGrassReady()?"tilled_soil":"grass",px,py,cell-3,cell-3);
                var node=game.farm().nodeAt(x,y);if(node!=null)drawSprite(node==com.nexorural.farm.WorldNodeType.TREE?"tree":"mushroom",px+1,py+1,cell-5,cell-5);
                if(tile.getCrop()!=null)drawSprite(tile.getCrop().name().toLowerCase(),px+1,py+1,cell-5,cell-5);
                if(tile.isWatered())drawSprite("pond",px+cell-17,py+cell-17,14,14);
                for(var drone:game.fleet().all())if(x==game.farm().getX(drone.id)&&y==game.farm().getY(drone.id))drawSprite("drone",px+(drone.id==game.activeDroneId()?4:10),py+(drone.id==game.activeDroneId()?4:10),drone.id==game.activeDroneId()?cell-11:cell-21,drone.id==game.activeDroneId()?cell-11:cell-21);
            }
        }else if(screen==Screen.MINE){
            float cell=43,startX=70,startY=350;
            for(int y=0;y<game.mine().height();y++)for(int x=0;x<game.mine().width();x++){
                OreType ore=game.mine().oreAt(x,y);if(ore==null)continue;
                String key=ore==OreType.COPPER?"copper":ore==OreType.CRYSTAL?"crystal":"stone";
                float px=startX+x*cell,py=startY+(game.mine().height()-1-y)*cell;drawSprite(key,px+2,py+2,cell-7,cell-7);
                if(x==game.mine().x()&&y==game.mine().y())drawSprite("drone",px+7,py+5,cell-15,cell-15);
            }
        }else if(screen==Screen.EDITOR){drawSprite("drone",395,716,42,42);}
        else if(screen==Screen.INVENTORY){
            int i=0;for(Resource r:Resource.values()){if(game.inventory().count(r)<=0)continue;String key=r.name().toLowerCase();if(sprites.containsKey(key)){float y=655-(i%16)*27;drawSprite(key,395,y-10,22,22);}i++;}
        }
        batch.end();
    }
    private void drawSprite(String name,float x,float y,float w,float h){Texture t=sprites.get(name);if(t!=null)batch.draw(t,x,y,w,h);}

    private void drawMenuShapes(){
        shapes.setColor(BG);shapes.rect(0,0,VW,VH);
        shapes.setColor(FOREST);shapes.rect(26,470,428,260);
        shapes.setColor(LEAF);shapes.rect(60,500,360,92);
        // Decorative field rows and friendly drone.
        shapes.setColor(SOIL);for(int r=0;r<3;r++)shapes.rect(83,518+r*24,314,10);
        shapes.setColor(GOLD);shapes.circle(240,658,20);shapes.setColor(PANEL);shapes.circle(240,628,17);shapes.setColor(WATER);shapes.circle(240,628,6);
        button(72,360,336,58,"NOVO JOGO","START");button(72,292,336,54,"CONTINUAR","CONTINUE");button(72,220,336,52,"AULAS DE JAVA","LESSON");button(72,150,336,46,audioEnabled?"SOM: LIGADO":"SOM: DESLIGADO","TOGGLE_AUDIO");button(72,90,336,44,"ESTATÍSTICAS","STATS");
    }
    private void drawFarmShapes(){
        shapes.setColor(BG);shapes.rect(0,0,VW,VH);panel(18,728,444,54);
        float cell=farmCell(),startX=farmStartX(),startY=farmStartY();
        for(int y=0;y<game.farm().getHeight();y++)for(int x=0;x<game.farm().getWidth();x++){
            var t=game.farm().tileAt(x,y);float px=startX+x*cell,py=startY+(game.farm().getHeight()-1-y)*cell;
            shapes.setColor(t.isTilled()?SOIL:(!t.isGrassReady()?MUTED:LEAF));shapes.rect(px,py,cell-3,cell-3);
            if(t.isWatered()){shapes.setColor(WATER);shapes.circle(px+cell/2-1,py+cell/2-1,Math.max(3,cell*.12f));}
            if(t.getCrop()!=null){shapes.setColor(t.canHarvest()?GOLD:FOREST);shapes.circle(px+cell/2-1,py+cell/2-1,t.canHarvest()?Math.max(6,cell*.23f):Math.max(5,cell*.16f));shapes.setColor(LEAF);shapes.rect(px+cell/2-2,py+cell/2-7,3,11);}
            if(x==selectedX&&y==selectedY){shapes.setColor(PANEL);shapes.rect(px,py,cell-3,3);shapes.rect(px,py,3,cell-3);shapes.rect(px+cell-6,py,3,cell-3);}
        }
        panel(18,270,444,66);panel(18,92,444,54);
        if(programRunning){
            button(26,210,426,44,"PARAR EXECUÇÃO","STOP");
        }else{
            button(26,210,98,44,"CÓDIGO","EDITOR");
            button(132,210,98,44,"EXECUTAR","RUN");
            button(238,210,98,44,"SIMULAR","SIMULATE");
            button(344,210,108,44,"PESQUISA","TECH");
            button(26,154,80,42,"DIA +","DAY");
            button(110,154,80,42,"DRONE","NEXT_DRONE");
            button(194,154,80,42,"MINA","MINE");
            button(278,154,80,42,"AULAS","LESSON");
            button(362,154,90,42,"ITENS","INVENTORY");
        }
    }
    private void drawEditorShapes(){
        shapes.setColor(FOREST);shapes.rect(0,0,VW,VH);panelDark(18,210,444,500);button(26,142,132,48,"EXECUTAR","RUN");button(174,142,132,48,"SIMULAR","SIMULATE");button(322,142,132,48,"EXEMPLO","LOAD_EXAMPLE");button(26,82,130,44,"DOCUMENTAÇÃO","DOCS");button(166,82,130,44,"SALVAR","SAVE");button(306,82,148,44,"FAZENDA","FARM");
        // Code input canvas is deliberately large to make phone editing practical.
        shapes.setColor(DARK);shapes.rect(28,252,424,430);shapes.setColor(new Color(.19f,.34f,.27f,1));shapes.rect(28,650,424,32);
    }
    private void drawInventoryShapes(){
        shapes.setColor(BG);shapes.rect(0,0,VW,VH);panel(18,720,444,62);panel(18,188,444,510);
        button(26,126,128,44,"COMPRAR 5","BUY_SELECTED");button(166,126,128,44,"VENDER 1","SELL_SELECTED");button(306,126,146,44,"TROCAR CULTURA","CROP");button(26,70,130,44,"VENDER MADEIRA","SELL_WOOD");button(166,70,130,44,"VENDER MINÉRIO","SELL_ORE");button(306,70,146,44,"VOLTAR","FARM");
    }
    private void drawMineShapes(){
        shapes.setColor(new Color(.13f,.15f,.14f,1));shapes.rect(0,0,VW,VH);panelDark(18,300,444,420);
        float cell=43,startX=70,startY=350;
        for(int y=0;y<game.mine().height();y++)for(int x=0;x<game.mine().width();x++){
            float px=startX+x*cell,py=startY+(game.mine().height()-1-y)*cell;OreType ore=game.mine().oreAt(x,y);
            shapes.setColor(ore==null?new Color(.25f,.28f,.26f,1):ore==OreType.STONE?new Color(.48f,.49f,.45f,1):ore==OreType.COPPER?new Color(.70f,.40f,.24f,1):ore==OreType.IRON?new Color(.55f,.62f,.68f,1):new Color(.39f,.79f,.75f,1));
            shapes.rect(px,py,cell-3,cell-3);
            if(x==game.mine().x()&&y==game.mine().y()){shapes.setColor(GOLD);shapes.rect(px,py,cell-3,3);shapes.rect(px,py,3,cell-3);}
        }
        button(25,225,86,42,"←","M_WEST");button(119,225,86,42,"↑","M_NORTH");button(213,225,86,42,"↓","M_SOUTH");button(307,225,86,42,"→","M_EAST");button(25,166,132,44,"MINERAR","DIG");button(169,166,132,44,"DESCER","DESCEND");button(313,166,142,44,"FAZENDA","FARM");navButtons();
    }
    private void drawTechShapes(){
        shapes.setColor(BG);shapes.rect(0,0,VW,VH);panel(18,718,444,64);panel(18,110,444,590);
        button(26,660,204,40,"LINGUAGEM","TECH_LANG");button(244,660,210,40,"FAZENDA","TECH_FARM");
        if(!farmResearchTab){
            int i=0;
            for(ProgramFeature f:ProgramFeature.values()){
                if(f==ProgramFeature.HARVEST)continue;
                boolean unlocked=game.isFeatureUnlocked(f),available=game.canUnlockFeature(f);
                String label=(unlocked?"[OK] ":available?"[LIBERAR] ":"[BLOQ] ")+f.title+" · "+f.costLabel();
                button(26,610-i*47,428,40,label,"FEATURE_"+f.name());i++;
            }
        }else{
            int i=0;for(Technology t:Technology.values()){float y=610-i*54;button(26,y,428,46,(game.techTree().isUnlocked(t)?"✓ ":"")+t.title,"TECH_"+t.name());i++;}
        }
        button(26,54,428,46,"VOLTAR À FAZENDA","FARM");
    }
    private void drawDocsShapes(){shapes.setColor(BG);shapes.rect(0,0,VW,VH);panel(18,120,444,660);button(26,54,428,50,"VOLTAR AO CÓDIGO","EDITOR");}
    private void drawStatsShapes(){shapes.setColor(BG);shapes.rect(0,0,VW,VH);panel(18,120,444,660);button(26,54,428,50,"VOLTAR AO MENU","MENU");}
    private void drawLessonShapes(){
        shapes.setColor(BG);shapes.rect(0,0,VW,VH);panel(18,200,444,580);LearningMission mission=game.currentMission();
        button(26,126,204,48,"USAR EXEMPLO","LOAD_MISSION");button(244,126,210,48,"IR PARA O CÓDIGO","EDITOR");button(26,66,428,46,"VOLTAR À FAZENDA","FARM");
    }
    private void navButtons(){button(18,18,82,54,"FAZENDA","FARM");button(106,18,82,54,"CÓDIGO","EDITOR");button(194,18,82,54,"MINA","MINE");button(282,18,82,54,"PESQUISA","TECH");button(370,18,92,54,"ITENS","INVENTORY");}
    private void panel(float x,float y,float w,float h){shapes.setColor(PANEL);shapes.rect(x,y,w,h);}
    private void panelDark(float x,float y,float w,float h){shapes.setColor(new Color(.21f,.36f,.29f,1));shapes.rect(x,y,w,h);}
    private void button(float x,float y,float w,float h,String label,String action){
        if(action.startsWith("TECH_")&&!action.equals("TECH_LANG")&&!action.equals("TECH_FARM"))
            shapes.setColor(game.techTree().isUnlocked(Technology.valueOf(action.substring(5)))?LEAF:FOREST);
        else if(action.startsWith("FEATURE_")){
            ProgramFeature f=ProgramFeature.valueOf(action.substring(8));
            shapes.setColor(game.isFeatureUnlocked(f)?LEAF:(f.isAvailable(game.unlockedFeatures())?FOREST:MUTED));
        }else shapes.setColor(FOREST);
        shapes.rect(x,y,w,h);buttons.add(new UiButton(x,y,w,h,label,action));
    }
    private void drawMenuText(){font.setColor(PANEL);font.getData().setScale(2.3f);font.draw(batch,"NEXO RURAL",96,752);font.getData().setScale(1.1f);font.draw(batch,"APRENDA JAVA AUTOMATIZANDO UMA FAZENDA",57,722);font.setColor(INK);font.draw(batch,"Plante, programe seu drone e automatize tarefas.",76,448);font.draw(batch,"Use recursos para liberar novos comandos e tecnologias.",62,426);}
    private void drawFarmText(){
        font.setColor(FOREST);font.getData().setScale(1.55f);font.draw(batch,"Fazenda central",30,762);font.getData().setScale(1f);
        font.setColor(MUTED);font.draw(batch,"DIA "+(game.farm().getTicks()+1)+"  •  DRONE "+game.activeDroneId()+" / "+game.fleet().size(),30,741);
        font.setColor(FOREST);font.draw(batch,"◈ "+game.inventory().coins(),370,760);
        font.draw(batch,"Nível "+game.progression().level()+"  •  XP "+game.progression().xp()+"  •  FENO "+game.inventory().count(Resource.HAY),30,713);
        font.setColor(INK);font.draw(batch,"Terreno: "+selectedX+", "+selectedY+"  |  "+selectedCrop.name(),30,314);
        font.draw(batch,"Sementes: "+game.inventory().count(selectedCrop.seed)+"   Colheita: "+game.inventory().count(selectedCrop.harvest),30,292);
        font.setColor(MUTED);
        if(programRunning)font.draw(batch,"Drone executando o programa... toque em PARAR para cancelar",30,126);
        else font.draw(batch,shortStatus(status,64),30,126);
        font.draw(batch,shortStatus(console,64),30,106);
    }
    private void drawEditorText(){font.setColor(GOLD);font.getData().setScale(1.35f);font.draw(batch,"LABORATÓRIO DE AUTOMAÇÃO",30,758);font.getData().setScale(1f);font.setColor(PANEL);font.draw(batch,"Edite o código tocando na área escura. O teclado do celular será aberto.",30,730);String[] lines=game.program().split("\\R",-1);int total=lines.length;int start=Math.max(0,total-18);for(int i=start;i<total;i++){String line=lines[i];if(editorActive&&i==lines.length-1)line=line+"  |";float y=622-(i-start)*21;font.setColor(MUTED);font.draw(batch,String.format("%02d",i+1),36,y);if(game.lastResult()!=null&&!game.lastResult().success()&&game.lastResult().line()==i+1)font.setColor(RED);else if(line.stripLeading().startsWith("//"))font.setColor(MUTED);else if(line.contains("if")||line.contains("else")||line.contains("while")||line.contains("for")||line.contains("int ")||line.contains("double ")||line.contains("boolean ")||line.contains("void "))font.setColor(GOLD);else if(line.contains("drone.")||line.contains("mine.")||line.contains("shop.")||line.contains("inventory."))font.setColor(new Color(.70f,.86f,.62f,1));else font.setColor(new Color(.87f,.91f,.84f,1));font.draw(batch,shortStatus(line,54),64,y);}font.setColor(GOLD);font.draw(batch,editorActive?"EDIÇÃO ATIVA  ·  Enter cria linha  ·  Backspace apaga":"Toque no código para editar",38,664);font.setColor(PANEL);font.draw(batch,"CONSOLE",30,235);font.setColor(new Color(.82f,.91f,.83f,1));if(game.lastResult()!=null){ProgramResult r=game.lastResult();String result=r.success()?"Executado: "+r.instructions()+" instruções":"Erro "+(r.line()>0?"na linha "+r.line()+": ":"")+r.error();font.draw(batch,shortStatus(result,60),30,215);int i=0;for(String l:r.log()){if(i++>2)break;font.draw(batch,shortStatus(l,65),30,194-i*18);}}else font.draw(batch,shortStatus(console,65),30,210);font.setColor(GOLD);font.draw(batch,"Limite seguro: 20.000 instruções / 250 ms por execução",30,185);}
    private void drawInventoryText(){font.setColor(FOREST);font.getData().setScale(1.6f);font.draw(batch,"Armazém e comércio",30,760);font.getData().setScale(1f);font.draw(batch,"Moedas: "+game.inventory().coins()+"  |  Espaço: "+game.inventory().usedSlots()+" / "+game.inventory().capacity(),30,733);font.draw(batch,"Cultura selecionada: "+selectedCrop.name()+"  ·  semente "+game.inventory().count(selectedCrop.seed),30,704);int y=672;for(Resource r:Resource.values()){int count=game.inventory().count(r);if(count>0||r.isCrop()){font.setColor(r.isCrop()?FOREST:MUTED);font.draw(batch,r.name()+": "+count,38,y);y-=27;}}font.setColor(MUTED);font.draw(batch,"Venda colheitas para obter moedas e compre sementes.",30,210);}
    private void drawMineText(){font.setColor(GOLD);font.getData().setScale(1.5f);font.draw(batch,"MINA SUBTERRÂNEA",30,760);font.getData().setScale(1f);font.setColor(PANEL);font.draw(batch,"Camada "+(game.mine().depth()+1)+" / "+game.mine().maxDepth()+"   •   Broca nível "+game.mine().drillPower(),30,730);OreType ore=game.mine().currentOre();font.draw(batch,"Drone: "+game.mine().x()+", "+game.mine().y()+"   •   Depósito: "+(ore==null?"Nenhum":ore.name()),30,278);font.draw(batch,"Use as setas para mover e MINERAR para coletar.",30,252);font.setColor(GOLD);font.draw(batch,"Recursos: pedra "+game.inventory().count(Resource.STONE)+" · cobre "+game.inventory().count(Resource.COPPER)+" · ferro "+game.inventory().count(Resource.IRON),28,120);}
    private void drawTechText(){
        font.setColor(FOREST);font.getData().setScale(1.6f);font.draw(batch,"Árvore de desbloqueios",30,760);font.getData().setScale(1f);
        if(!farmResearchTab){
            font.draw(batch,"Feno: "+game.inventory().count(Resource.HAY)+"  |  Madeira: "+game.inventory().count(Resource.WOOD),30,733);
            font.draw(batch,"Desbloqueie recursos e estruturas de programação usando o que coletou.",30,713);
        }else{
            font.draw(batch,"Nível "+game.progression().level()+"  •  Moedas "+game.inventory().coins(),30,733);
            int i=0;for(Technology t:Technology.values()){float y=635-i*54;font.setColor(FOREST);font.draw(batch,t.title,40,y);font.setColor(INK);font.draw(batch,t.description+"  •  "+t.cost+" moedas · nível "+t.requiredLevel,40,y-18);font.setColor(GOLD);font.draw(batch,game.techTree().isUnlocked(t)?"Desbloqueada":"Toque para pesquisar",300,y-18);i++;}
        }
    }
    private void drawLessonText(){font.setColor(FOREST);font.getData().setScale(1.65f);font.draw(batch,"Academia Java",30,758);font.getData().setScale(1f);LearningMission m=game.currentMission();if(m==null){font.draw(batch,"Parabéns! Você concluiu todas as aulas disponíveis.",30,704);font.draw(batch,"Continue explorando, produzindo e desbloqueando tecnologias.",30,676);}else{font.setColor(GOLD);font.draw(batch,m.title,30,710);font.setColor(INK);font.draw(batch,m.objective,30,678);font.setColor(MUTED);font.draw(batch,"CONCEITO",30,634);font.setColor(FOREST);font.draw(batch,m.topic,30,610);font.setColor(MUTED);font.draw(batch,"DESAFIO",30,564);font.setColor(INK);font.draw(batch,"Escreva um programa que resolva o objetivo usando o conceito",30,540);font.draw(batch,"da aula. Execute-o para validar sua solução e ganhar "+m.reward+" moedas.",30,518);font.setColor(MUTED);font.draw(batch,"EXEMPLO DE CÓDIGO",30,474);String[] lines=m.example.split("\\R");int y=445;for(int i=0;i<Math.min(lines.length,10);i++){font.setColor(FOREST);font.draw(batch,shortStatus(lines[i],64),38,y);y-=24;}font.setColor(GOLD);font.draw(batch,"A aula só avança quando seu programa usa o conceito exigido.",30,220);}}
    private void drawStatsText(){
        var st=game.statistics();font.setColor(FOREST);font.getData().setScale(1.65f);font.draw(batch,"Estatísticas e conquistas",28,754);font.getData().setScale(1.0f);
        String[] metrics={"Programas executados: "+st.programsExecuted(),"Instruções executadas: "+st.instructionsExecuted(),"Dias avançados: "+st.daysAdvanced(),"Culturas colhidas: "+st.cropsHarvested(),"Madeira coletada: "+st.woodCollected(),"Minérios coletados: "+st.mineralsMined(),"Itens vendidos: "+st.itemsSold(),"Drones: "+game.fleet().size()+" / 4","Tecnologias: "+game.techTree().unlocked().size()};
        int y=710;for(String metric:metrics){font.setColor(INK);font.draw(batch,metric,32,y);y-=31;}
        font.setColor(FOREST);font.draw(batch,"CONQUISTAS",32,410);y=377;
        for(Achievement a:Achievement.values()){boolean won=a.unlocked(game);font.setColor(won?FOREST:MUTED);font.draw(batch,(won?"✓  ":"○  ")+a.title+" — "+a.description,32,y);y-=31;}
    }
    private void drawDocsText(){
        font.setColor(FOREST);font.getData().setScale(1.6f);font.draw(batch,"Manual da linguagem Nexo Java",28,754);font.getData().setScale(.91f);int y=719;
        String[] lines={
            "ESTRUTURA", "Pode usar public class Main { public static void main(String[] args) { ... } }",
            "ou escrever instruções diretamente. Cada instrução termina com ;",
            "TIPOS E VARIÁVEIS", "int, double, boolean e String. Ex.: int ciclos = 3;",
            "Operadores: + - * / %  == != < <= > >= && || !",
            "DECISÕES E REPETIÇÕES", "if (condição) { ... } else { ... }",
            "while (condição) { ... }   for (int i=0; i<3; i++) { ... }",
            "MÉTODOS", "void regar(int vezes) { ... }   regar(3);",
            "API DO DRONE", "drone.move(NORTH|EAST|SOUTH|WEST); drone.till();",
            "drone.plant(WHEAT); drone.water(); drone.harvest();",
            "drone.canHarvest(); drone.getX(); drone.getY(); drone.getDirection();",
            "drone.getEntityType(); drone.getGroundType(); drone.getWater();",
            "drone.canChop(); drone.chop(); drone.canGather(); drone.gather();",
            "INVENTÁRIO E COMÉRCIO", "inventory.getItemCount(WHEAT); shop.getCost(WHEAT); shop.trade(WHEAT);",
            "MINERAÇÃO E JOGO", "mine.canMine(); mine.dig(); mine.getOre(); mine.descend(); mine.getDepth();",
            "game.getTickCount(); console.log(\"olá\"); console.clear(); drone.spawnDrone();",
            "LIMITES DE SEGURANÇA", "Até 65.536 caracteres, 20.000 instruções e 250 ms por programa.",
            "Sem imports, rede, arquivos, reflexão, threads, processos ou bibliotecas externas.",
            "Arrays e classes Java arbitrárias ainda não fazem parte desta linguagem educativa."
        };
        for(String line:lines){font.setColor(line.equals(line.toUpperCase())?GOLD:INK);font.draw(batch,shortStatus(line,70),30,y);y-=25;}
    }
    private void drawButtonLabels(){font.getData().setScale(.92f);for(UiButton b:buttons){font.setColor(PANEL);font.draw(batch,b.label,b.x+Math.max(8,(b.w-b.label.length()*7.0f)/2),b.y+b.h/2+4);}font.getData().setScale(1.05f);}
    private String shortStatus(String s,int max){if(s==null)return "";return s.length()>max?s.substring(0,max-1)+"…":s;}
    private float farmCell(){return Math.min(43f,344f/Math.max(game.farm().getWidth(),game.farm().getHeight()));}
    private float farmStartX(){return (VW-game.farm().getWidth()*farmCell())/2f;}
    private float farmStartY(){return 350f+(344f-game.farm().getHeight()*farmCell())/2f;}
    private void handleTouch(float x,float y){
        if(screen==Screen.EDITOR&&editorActive&&y>=252&&y<=682){placeEditorCursor(x,y);return;}
        for(int i=buttons.size()-1;i>=0;i--){UiButton b=buttons.get(i);if(b.contains(x,y)){onAction(b.action);return;}}
        if(screen==Screen.FARM&&!programRunning){float cell=farmCell(),startX=farmStartX(),startY=farmStartY();int gx=(int)((x-startX)/cell),gy=game.farm().getHeight()-1-(int)((y-startY)/cell);if(gx>=0&&gy>=0&&gx<game.farm().getWidth()&&gy<game.farm().getHeight()&&x<startX+game.farm().getWidth()*cell&&y<startY+game.farm().getHeight()*cell){selectedX=gx;selectedY=gy;status="Terreno selecionado; mova o drone pelo programa.";}}
        else if(screen==Screen.EDITOR&&x>=28&&x<=452&&y>=252&&y<=682){placeEditorCursor(x,y);editorActive=true;Gdx.input.setOnscreenKeyboardVisible(true);}
        else if(screen==Screen.MINE){float cell=43,startX=70,startY=350;int gx=(int)((x-startX)/cell),gy=game.mine().height()-1-(int)((y-startY)/cell);if(gx>=0&&gy>=0&&gx<game.mine().width()&&gy<game.mine().height()&&x<startX+game.mine().width()*cell&&y<startY+game.mine().height()*cell){game.mine().moveToForUi(gx,gy);save();}}
    }
    private void onAction(String a){
        if(programRunning&&!a.equals("STOP"))return;
        if(!a.equals("TOGGLE_AUDIO"))playSound("button");
        switch(a){
            case "TOGGLE_AUDIO"->{toggleAudio();}
            case "MENU"->{screen=Screen.MENU;}
            case "START"->{game.reset();selectedX=0;selectedY=0;selectedCrop=CropType.WHEAT;screen=Screen.FARM;status="Nova fazenda criada.";save();}
            case "CONTINUE"->{screen=Screen.FARM;}
            case "FARM"->{screen=Screen.FARM;editorActive=false;Gdx.input.setOnscreenKeyboardVisible(false);}
            case "EDITOR"->{screen=Screen.EDITOR;editorActive=false;editorCursor=game.program().length();}
            case "DOCS"->{screen=Screen.DOCS;}
            case "STATS"->{screen=Screen.STATS;}
            case "SAVE"->{save();status="Jogo salvo com sucesso.";}
            case "INVENTORY"->screen=Screen.INVENTORY;case "MINE"->screen=Screen.MINE;case "TECH"->{farmResearchTab=false;screen=Screen.TECH;}
            case "TECH_LANG"->{farmResearchTab=false;}
            case "TECH_FARM"->{farmResearchTab=true;}case "LESSON"->screen=Screen.LESSON;
            case "TILL"->{game.farm().moveToForUi(game.activeDroneId(),selectedX,selectedY);status=game.farm().till(game.activeDroneId())?"Solo preparado.":"Este terreno já está preparado.";save();}
            case "PLANT"->{game.farm().moveToForUi(game.activeDroneId(),selectedX,selectedY);status=game.farm().plant(game.activeDroneId(),selectedCrop)?"Semente plantada.":"Verifique o solo, as sementes e os desbloqueios.";save();}
            case "WATER"->{game.farm().moveToForUi(game.activeDroneId(),selectedX,selectedY);status=game.farm().water(game.activeDroneId())?"Plantação irrigada.":"Não foi possível irrigar este terreno.";save();}
            case "HARVEST"->{game.farm().moveToForUi(game.activeDroneId(),selectedX,selectedY);boolean harvested=game.harvestActive();status=harvested?"Colheita armazenada.":"A planta ainda não está pronta ou o armazém está cheio.";if(harvested)playSound("harvest");save();}
            case "DAY"->{game.advanceDay();status="Novo ciclo concluído. As plantas irrigadas cresceram.";save();}
            case "CROP"->{CropType[] options=game.farm().unlockedCrops().toArray(new CropType[0]);if(options.length>0){int idx=0;for(int i=0;i<options.length;i++)if(options[i]==selectedCrop)idx=i;selectedCrop=options[(idx+1)%options.length];status="Cultura selecionada: "+selectedCrop.name();}}
            case "NEXT_DRONE"->{if(game.fleet().size()<2){status="Pesquise a Oficina de automação para construir drones adicionais.";}else{int id=game.selectNextDrone();selectedX=game.farm().getX(id);selectedY=game.farm().getY(id);status="Agora controlando o Drone "+String.format("%02d",id)+".";save();}}
            case "RUN"->{
                if(programRunning)break;
                programRunning=true;executionCancelled=new AtomicBoolean(false);screen=Screen.FARM;status="Drone iniciando a rotina...";
                Thread runner=new Thread(()->{
                    try{
                        ProgramResult r=game.runProgram(game.program(),false,120,executionCancelled);
                        Gdx.app.postRunnable(()->{
                            programRunning=false;
                            selectedX=game.farm().getX(game.activeDroneId());selectedY=game.farm().getY(game.activeDroneId());
                            status=r.success()?(executionCancelled.get()?"Execução interrompida.":"Programa concluído."):"Erro de programação.";
                            console=describe(r);save();
                        });
                    }catch(Throwable ex){
                        Gdx.app.postRunnable(()->{programRunning=false;status="Falha na execução: "+shortStatus(ex.getMessage(),38);save();});
                    }
                },"NexoRural-ProgramRunner");
                runner.setDaemon(true);runner.start();
            }
            case "STOP"->{executionCancelled.set(true);status="Cancelando execução...";}
            case "SIMULATE"->{ProgramResult r=game.simulate(game.program());status=r.success()?"Simulação concluída; fazenda real preservada.":"Simulação encontrou um erro.";console=describe(r);save();}
            case "LOAD_EXAMPLE"->{if(game.currentMission()!=null){game.setProgram(game.currentMission().example);editorCursor=game.program().length();markDirty();}}
            case "LOAD_MISSION"->{if(game.currentMission()!=null)game.setProgram(game.currentMission().example);editorCursor=game.program().length();screen=Screen.EDITOR;markDirty();}
            case "CLEAR_CODE"->{game.setProgram("");editorCursor=0;markDirty();}
            case "BUY_SELECTED"->{status=game.buy(selectedCrop.seed,5)?"5 sementes de "+selectedCrop.name()+" compradas.":"Moedas ou espaço insuficientes.";save();}
            case "SELL_SELECTED"->{status=game.sell(selectedCrop.harvest)?"1 unidade de "+selectedCrop.name()+" vendida.":"Você não tem esta colheita para vender.";save();}
            case "SELL_WOOD"->{status=game.sell(Resource.WOOD)?"Madeira vendida.":"Você não tem madeira para vender.";save();}
            case "SELL_ORE"->{Resource ore=game.inventory().count(Resource.STONE)>0?Resource.STONE:game.inventory().count(Resource.COPPER)>0?Resource.COPPER:game.inventory().count(Resource.IRON)>0?Resource.IRON:Resource.CRYSTAL;status=game.sell(ore)?ore.name()+" vendido.":"Você não tem minério para vender.";save();}
            case "M_WEST"->{game.mine().move(Direction.WEST);save();}case "M_EAST"->{game.mine().move(Direction.EAST);save();}case "M_NORTH"->{game.mine().move(Direction.NORTH);save();}case "M_SOUTH"->{game.mine().move(Direction.SOUTH);save();}
            case "DIG"->{status=game.mine().dig()?"Minério coletado.":"Nada minerável aqui; broca insuficiente ou armazém cheio.";save();}
            case "DESCEND"->{status=game.techTree().isUnlocked(Technology.DEEP_MINING)&&game.mine().descend()?"Você desceu para uma camada mais profunda.":"Desbloqueie mineração profunda para descer.";save();}
            default->{
                if(a.startsWith("FEATURE_")){
                    ProgramFeature f=ProgramFeature.valueOf(a.substring(8));
                    boolean unlocked=game.unlockFeature(f);
                    status=game.isFeatureUnlocked(f)?"Já desbloqueado: "+f.title:unlocked?"Desbloqueado: "+f.title:"Reúna os recursos e desbloqueie os pré-requisitos.";
                    if(unlocked)playSound("unlock");save();
                }else if(a.startsWith("TECH_")){
                    Technology t=Technology.valueOf(a.substring(5));boolean unlocked=game.unlock(t);
                    status=unlocked?"Tecnologia desbloqueada: "+t.title:"Requisitos, moedas ou nível insuficientes.";
                    if(unlocked)playSound("unlock");save();
                }
            }
        }
    }
    private String describe(ProgramResult r){if(r.success())return r.log().isEmpty()?"Executado: "+r.instructions()+" instruções":"Executado: "+r.instructions()+" instruções · "+String.join(" / ",r.log());return (r.line()>0?"Linha "+r.line()+", coluna "+r.column()+": ":"")+r.error();}
    private void insertText(String value){String p=game.program();if(p.length()+value.length()>65_536)return;game.setProgram(p.substring(0,editorCursor)+value+p.substring(editorCursor));editorCursor+=value.length();markDirty();}
    private void insertIndentedNewLine(){String p=game.program();int lineStart=p.lastIndexOf("\n",Math.max(0,editorCursor-1))+1;String line=p.substring(lineStart,editorCursor);int i=0;while(i<line.length()&&(line.charAt(i)==' '||line.charAt(i)=='\t'))i++;String indent=line.substring(0,i);if(line.stripTrailing().endsWith("{"))indent+="    ";insertText("\n"+indent);}
    private void backspace(){String p=game.program();if(editorCursor>0){game.setProgram(p.substring(0,editorCursor-1)+p.substring(editorCursor));editorCursor--;markDirty();}}
    private void markDirty(){dirty=true;autosaveTimer=0;}
    private void placeEditorCursor(float x,float y){String[] lines=game.program().split("\\R",-1);int start=Math.max(0,lines.length-18);int row=Math.max(start,Math.min(lines.length-1,start+(int)((622-y)/21)));int index=0;for(int i=0;i<row;i++)index+=lines[i].length()+1;int column=Math.max(0,Math.min(lines[row].length(),(int)((x-42)/8)));editorCursor=Math.min(game.program().length(),index+column);}

    private void save(){try{saves.save(game.toSave());dirty=false;autosaveTimer=0;}catch(RuntimeException ex){status="Não foi possível salvar: "+shortStatus(ex.getMessage(),36);}}
    @Override public void pause(){if(programRunning)executionCancelled.set(true);save();if(music!=null)music.pause();}
    @Override public void resume(){if(music!=null&&audioEnabled)music.play();}
    @Override public void dispose(){save();if(music!=null)music.dispose();for(Sound sound:sounds.values())sound.dispose();sounds.clear();for(Texture texture:sprites.values())texture.dispose();sprites.clear();if(batch!=null)batch.dispose();if(shapes!=null)shapes.dispose();if(font!=null)font.dispose();}
    private record UiButton(float x,float y,float w,float h,String label,String action){boolean contains(float px,float py){return px>=x&&px<=x+w&&py>=y&&py<=y+h;}}
}
