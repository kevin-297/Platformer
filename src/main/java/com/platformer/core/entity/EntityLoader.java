package com.platformer.core.entity;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class EntityLoader {

    private final Gson gson;
    private final EntityRegistry registry;

    public EntityLoader(EntityRegistry registry){
        this.gson=new Gson();
        this.registry=registry;
    }

    public void loadVanilla(){
        String file="index.json";
        JsonObject index=readJson(file);
        JsonArray entities=getIfNotNull(index,"entities",file).getAsJsonArray();

        for(JsonElement element:entities){
            file=element.getAsString()+".json";
            try {
                loadEntity(file);
            }catch (RuntimeException e){
                throw new IllegalStateException("Failed to load "+file+": "+e.getMessage(),e);
            }
        }
    }

    private void loadEntity(String file){
        JsonObject entity=readJson(file);
        JsonObject movement=getIfNotNull(entity,"movement",file).getAsJsonObject();
        JsonObject interaction=getIfNotNull(entity,"interaction",file).getAsJsonObject();
        EntityType eType=new EntityType(
                getIfNotNull(entity,"id",file).getAsString(),
                getIfNotNull(entity,"width",file).getAsDouble(),
                getIfNotNull(entity,"height",file).getAsDouble(),
                getIfNotNull(entity,"storage",file).getAsInt(),
                new MovementStats(
                        getIfNotNull(movement,"maxHSpeed",file).getAsDouble(),
                        getIfNotNull(movement,"maxFallSpeed",file).getAsDouble(),
                        getIfNotNull(movement,"hAcceleration",file).getAsDouble(),
                        getIfNotNull(movement,"turnAcceleration",file).getAsDouble(),
                        getIfNotNull(movement,"jumpSpeed",file).getAsDouble(),
                        getIfNotNull(movement,"friction",file).getAsDouble()
                ),
                new InteractionStats(
                        getIfNotNull(interaction,"actionDelay",file).getAsDouble(),
                        getIfNotNull(interaction,"reach",file).getAsDouble()
                )
        );
        registry.register(eType);
    }
    private JsonElement getIfNotNull(JsonObject source,String key,String pathMessage){
        JsonElement element=source.get(key);
        if(element==null || element.isJsonNull())
            throw new IllegalStateException(pathMessage+": missing value of "+key);
        return element;
    }
    private InputStreamReader open(String p){
        String path="/data/vanilla/entities/"+p;
        InputStream in= EntityLoader.class.getResourceAsStream(path);
        if(in==null)throw new IllegalStateException("Resource not found: "+path);
        return new InputStreamReader(in, StandardCharsets.UTF_8);
    }
    private JsonObject readJson(String path){
        try(Reader reader=open(path)){
            JsonObject json =gson.fromJson(reader,JsonObject.class);

            if (json == null)
                throw new IllegalStateException(path + ": file is empty");

            int version= getIfNotNull(json,"format_version",path).getAsInt();
            if(version!=1)throw new IllegalStateException("Version mismatch: "+version+" is not compatible with v1");

            return json;
        }catch (IOException e){
            throw new UncheckedIOException(e);
        }
    }

}
