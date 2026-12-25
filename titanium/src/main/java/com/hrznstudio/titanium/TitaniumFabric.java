/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium;

import com.acula.neoport.fml.FabricModLoading;
import com.acula.neoport.fml.loading.FMLEnvironment;
import net.fabricmc.api.ModInitializer;

public class TitaniumFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricModLoading.construct(Titanium.MODID, container -> {
            new Titanium(container);
            if (FMLEnvironment.dist.isClient()) new TitaniumClient(container.getEventBus());
        });
    }
}
