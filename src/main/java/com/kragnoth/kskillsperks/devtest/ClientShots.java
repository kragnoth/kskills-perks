package com.kragnoth.kskillsperks.devtest;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.net.PerkActionPayload;
import com.kragnoth.kskillsperks.perk.Perk;
import com.kragnoth.kskillsperks.perk.PerkManager;
import com.kragnoth.kskillsperks.perk.ServerActions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.puffish.skillsmod.api.SkillsAPI;
import net.puffish.skillsmod.client.SkillsClientMod;

import java.io.File;
import java.util.List;
import java.util.Optional;

/** Dev-only: boots a client into a flat world, photographs every tree and the ore outlines, then quits. Pictures: run/client/shots. */
public final class ClientShots {
    private static final List<String> TREES = List.of("melee", "ranged", "engineer", "builder", "farmer", "explorer", "blood", "thaumaturgy");
    private static int step = 0, wait = 40;

    public static void init() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick(Minecraft.getInstance()));
    }

    private static void tick(Minecraft mc) {
        if (wait-- > 0) return;
        if (step == 0) {
            if (mc.getOverlay() != null || mc.screen == null) return;
            mc.options.pauseOnLostFocus = false;
            mc.createWorldOpenFlows().createFreshLevel("shots-" + System.currentTimeMillis(),
                    new LevelSettings("shots", GameType.SURVIVAL, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(1, false, false), WorldPresets::createFlatWorldDimensions, mc.screen);
            next(40);
        } else if (step == 1) {
            if (mc.player == null || mc.level == null || mc.screen != null) return;
            var id = mc.player.getUUID();
            mc.getSingleplayerServer().execute(() -> {
                var p = mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                for (String t : TREES) SkillsAPI.getCategory(tree(t)).orElseThrow().streamSkills().limit(9).toList().forEach(s -> s.unlock(p));
                for (int i = 0; i < 4; i++) p.level().setBlockAndUpdate(p.blockPosition().offset(i - 1, -1 - i % 2, 4), Blocks.GOLD_ORE.defaultBlockState());
                PerkManager.set(p, Perk.PROSPECTOR, "shots", 1, false);
                ServerActions.handle(p, PerkActionPayload.PROSPECT);
            });
            mc.player.setXRot(35);
            mc.player.setYRot(0);
            next(30);
        } else if (step == 2) {
            shot(mc, "ore_outline");
            next(10);
        } else if (step < 3 + TREES.size() * 2) {
            int i = step - 3;
            if (i % 2 == 0) SkillsClientMod.getInstance().openScreen(Optional.of(tree(TREES.get(i / 2))));
            else shot(mc, "tree_" + TREES.get(i / 2));
            next(8);
        } else {
            KSkillsPerks.LOGGER.info("[shots] done");
            mc.stop();
            wait = Integer.MAX_VALUE;
        }
    }

    private static Identifier tree(String name) {
        return Identifier.fromNamespaceAndPath("kskills", name);
    }

    private static void next(int ticks) {
        step++;
        wait = ticks;
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.takeScreenshot(mc.getMainRenderTarget(), image -> {
            try (image) {
                image.writeToFile(new File("shots", name + ".png"));
                KSkillsPerks.LOGGER.info("[shots] {}", name);
            } catch (Exception e) {
                KSkillsPerks.LOGGER.error("[shots] " + name, e);
            }
        });
    }
}
