package com.platformer.core.entity;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class EntityLoader {

    private final EntityRegistry registry;

    public EntityLoader(EntityRegistry registry){
        this.registry=registry;
    }

    public void loadVanilla(){
        Gson gson=new Gson();
        JsonObject index=gson.fromJson(open("/data/vanilla/entities/index.json"),JsonObject.class);
        JsonArray entities=index.getAsJsonArray("entities");

        for(JsonElement element:entities){
            JsonObject entity=gson.fromJson(open("/data/vanilla/entities/"+element.getAsString()+".json"),JsonObject.class);

            int version=entity.get("format_version").getAsInt();
            if(version!=1)throw new IllegalStateException("Version mismatch: "+version+" is not compatible with v1");

            JsonObject movement=entity.getAsJsonObject("movement");
            JsonObject interaction=entity.getAsJsonObject("interaction");
            EntityType eType=new EntityType(
                    entity.get("id").getAsString(),
                    entity.get("width").getAsDouble(),
                    entity.get("height").getAsDouble(),
                    entity.get("storage").getAsInt(),
                    new MovementStats(
                            movement.get("maxHSpeed").getAsDouble(),
                            movement.get("maxFallSpeed").getAsDouble(),
                            movement.get("hAcceleration").getAsDouble(),
                            movement.get("turnAcceleration").getAsDouble(),
                            movement.get("jumpSpeed").getAsDouble(),
                            movement.get("friction").getAsDouble()
                    ),
                    new InteractionStats(
                            interaction.get("actionDelay").getAsDouble(),
                            interaction.get("reach").getAsDouble()
                    )
            );
            registry.register(eType);
        }
    }

    private InputStreamReader open(String path){
        InputStream in= EntityLoader.class.getResourceAsStream(path);
        if(in==null)throw new IllegalStateException("Resource not found: "+path);
        return new InputStreamReader(in, StandardCharsets.UTF_8);
    }

}
