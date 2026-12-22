package io.github.dogeiscut.inventory_spirits;

import com.mojang.logging.LogUtils;
import io.github.dogeiscut.inventory_spirits.registry.ISConfig;
import io.github.dogeiscut.inventory_spirits.registry.ISEntities;
import io.github.dogeiscut.inventory_spirits.registry.ISParticles;
import io.github.dogeiscut.inventory_spirits.registry.ISSoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;

@Mod(InventorySpirits.ID)
public class InventorySpirits {
    public static final String ID = "inventory_spirits";

    public static final Logger LOGGER = LogUtils.getLogger();

    public InventorySpirits(IEventBus modEventBus, ModContainer modContainer) {

        ISEntities.register(modEventBus);
        ISParticles.register(modEventBus);
        ISSoundEvents.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, ISConfig.Server.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ISConfig.Client.SPEC);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }
}