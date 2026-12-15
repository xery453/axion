package dev.client;

import dev.client.modules.Crosshair;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class ClientMod implements ClientModInitializer {
    /** Project name: shown in the GUI, used for the config file name. Change it here. */
    public static final String NAME = "Axion";

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(ModuleManager::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Config.save());

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.fromNamespaceAndPath("client", "modules"),
                (graphics, tickCounter) -> ModuleManager.renderHud(graphics));

        // custom crosshair replaces the vanilla one while the module is on
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, tickCounter) -> {
            Crosshair c = ModuleManager.get(Crosshair.class);
            if (c == null || !c.draw(graphics)) original.render(graphics, tickCounter);
        });
    }
}
