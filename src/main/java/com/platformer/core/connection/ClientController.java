package com.platformer.core.connection;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ClientController {

    private record StampedIntent(Intent intent,long timestamp){}

    private final long INTENT_EXPIRY =50_000_000L;

    private volatile StampedIntent intent=new StampedIntent(Intent.empty(),0);
    private final Queue<Command> commands=new ConcurrentLinkedQueue<>();

    public void submit(ClientMessage message){
        this.commands.addAll(message.commands());
        this.intent = new StampedIntent(message.intent(),System.nanoTime());
    }

    public Intent poll(){
        return System.nanoTime() - this.intent.timestamp() < INTENT_EXPIRY ? intent.intent() : Intent.empty();
    }

    public List<Command> drainCommands(){
        List<Command> out=new ArrayList<>();

        Command command;
        while((command=commands.poll())!=null)
            out.add(command);

        return out;

    }


}
