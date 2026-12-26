package com.kragnoth.kskillsperks.client;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = KSkillsPerks.MOD_ID, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() { }

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(KSkillsPerks.id("main"));

    public static final KeyMapping MAGNET = new KeyMapping("key.kskills_perks.magnet", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY);
    public static final KeyMapping DASH = new KeyMapping("key.kskills_perks.dash", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping PROSPECT = new KeyMapping("key.kskills_perks.prospect", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);

    public static final KeyMapping REACH = new KeyMapping("key.kskills_perks.reach", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, CATEGORY);

    /** Ponder scenes for other mods' items (Thaumaturge), only when the Ponder library (Create 6) is installed. */
    @SubscribeEvent
    public static void onClientSetup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        if (net.neoforged.fml.ModList.get().isLoaded("ponder")) {
            com.kragnoth.kskillsperks.client.ponder.KPonderPlugin.register();
        }
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(MAGNET);
        event.register(DASH);
        event.register(PROSPECT);
        event.register(REACH);
    }
}
