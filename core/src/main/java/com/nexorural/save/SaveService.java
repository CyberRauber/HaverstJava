package com.nexorural.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

/** Crash-resilient local save with temporary file and previous-version backup. */
public final class SaveService {
    private static final String FILE="nexo-rural-save.json";
    private static final String TEMP=FILE+".tmp";
    private static final String BACKUP=FILE+".bak";
    private final Json json=new Json();
    public SaveService(){json.setOutputType(JsonWriter.OutputType.json);json.setIgnoreUnknownFields(true);}
    public void save(GameSave data){
        if(data==null)throw new IllegalArgumentException("Save vazio");
        FileHandle target=Gdx.files.local(FILE),temp=Gdx.files.local(TEMP),backup=Gdx.files.local(BACKUP);
        temp.writeString(json.toJson(data),false,"UTF-8");
        if(target.exists())target.copyTo(backup);
        temp.moveTo(target);
    }
    public GameSave load(){
        FileHandle target=Gdx.files.local(FILE),backup=Gdx.files.local(BACKUP);
        if(target.exists())try{return read(target);}catch(RuntimeException ex){target.copyTo(Gdx.files.local(FILE+".corrupt"));}
        if(backup.exists())try{return read(backup);}catch(RuntimeException ignored){}
        return null;
    }
    private GameSave read(FileHandle file){GameSave data=json.fromJson(GameSave.class,file);if(data==null)throw new IllegalStateException("Save vazio");if(data.version<1||data.version>5)throw new IllegalStateException("Versão de save não suportada");return data;}
}
