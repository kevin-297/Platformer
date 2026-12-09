package com.platformer.core.entity;

import com.platformer.core.world.Block;

public class Inventory {

    private final Block[] storage;
    private final int capacity;

    private int selected=0;

    public Inventory(int capacity){
        this.storage=new Block[capacity];
        this.capacity=capacity;
    }

    public int getCapacity(){
        return capacity;
    }
    public int getSelected(){
        return selected;
    }

    public boolean select(int slot){
        if(slot<0||slot>=getCapacity())return false;
        selected=slot;
        return true;
    }
    public void cycle(int delta){
        if(getCapacity()==0)return;
        select(Math.floorMod(getSelected() + delta, getCapacity()));
    }

    public boolean add(Block block){
        for(int i=0;i<getCapacity();i++){
            if(storage[i]==null) {
                return set(i,block);
            }
        }
        return false;
    }
    public boolean set(int index,Block block){
        if(index<0||index>=getCapacity())
            return false;

        storage[index]=block;
        return true;
    }

    public boolean remove(int index){
        if(index<0||index>=getCapacity())return false;
        storage[index]=null;
        return true;
    }

    public Block poll(int index){
        Block block =get(index);
        remove(index);
        return block;
    }
    public Block get(int index){
        return (index>=getCapacity()|| index<0)?null:storage[index];
    }

}
