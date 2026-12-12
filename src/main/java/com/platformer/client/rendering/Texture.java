package com.platformer.client.rendering;

import com.platformer.core.entity.EntityRegistry;
import com.platformer.core.entity.EntityType;
import com.platformer.core.world.Block;

import java.awt.*;
import java.util.EnumMap;
import java.util.HashMap;

public class Texture {

    private final EntityRegistry eRegistry;

    private final EnumMap<Block, Color> blocks=new EnumMap<>(Block.class);
    private final HashMap<EntityType,Color> entities=new HashMap<>();

    public Texture(EntityRegistry eRegistry){
        this.eRegistry=eRegistry;

        loadBlockTextures();
        loadEntityTextures();
    }

    private void loadBlockTextures(){
        blocks.put(Block.GRASS,new Color(90,170,60));
        blocks.put(Block.DIRT,new Color(130,90,50));
        blocks.put(Block.STONE,new Color(120,120,120));
    }
    private void loadEntityTextures(){
        entities.put(eRegistry.get("vanilla:human"),Color.black);
        entities.put(eRegistry.get("vanilla:slime"),Color.green);
    }

    public Color getBlockColor(Block block){
        return blocks.get(block);
    }
    public Color getEntityColor(EntityType type){
        return entities.get(type);
    }

}
