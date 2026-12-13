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
        String path="index.json";
        JsonObject index=readJson(path);
        JsonArray entities=getIfNotNull(index,"entities",path).getAsJsonArray();

        for(JsonElement element:entities){
            path=element.getAsString()+".json";
            JsonObject entity=readJson(path);
            JsonObject movement=getIfNotNull(entity,"movement",path).getAsJsonObject();
            JsonObject interaction=getIfNotNull(entity,"interaction",path).getAsJsonObject();
            EntityType eType=new EntityType(
                    getIfNotNull(entity,"id",path).getAsString(),
                    getIfNotNull(entity,"width",path).getAsDouble(),
                    getIfNotNull(entity,"height",path).getAsDouble(),
                    getIfNotNull(entity,"storage",path).getAsInt(),
                    new MovementStats(
                            getIfNotNull(movement,"maxHSpeed",path).getAsDouble(),
                            getIfNotNull(movement,"maxFallSpeed",path).getAsDouble(),
                            getIfNotNull(movement,"hAcceleration",path).getAsDouble(),
                            getIfNotNull(movement,"turnAcceleration",path).getAsDouble(),
                            getIfNotNull(movement,"jumpSpeed",path).getAsDouble(),
                            getIfNotNull(movement,"friction",path).getAsDouble()
                    ),
                    new InteractionStats(
                            getIfNotNull(interaction,"actionDelay",path).getAsDouble(),
                            getIfNotNull(interaction,"reach",path).getAsDouble()
                    )
            );
            registry.register(eType);
        }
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
