package com.acula.neoport.fml.event.lifecycle;

import com.acula.neoport.bus.api.Event;

public class FMLClientSetupEvent extends Event {
    /** Setup is single threaded on Fabric, so the work runs immediately. */
    public void enqueueWork(Runnable work) {
        work.run();
    }
}
