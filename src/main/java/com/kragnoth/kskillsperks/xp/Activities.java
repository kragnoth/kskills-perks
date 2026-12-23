package com.kragnoth.kskillsperks.xp;

import com.kragnoth.kskillsperks.KSkillsPerks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.puffish.skillsmod.api.SkillsAPI;

/** Mod hooks report what a player did here; skill trees decide what it is worth ({@link ActivitySource}). */
public final class Activities {
    private Activities() { }

    /** Start the game with -Dkskills.debugActivities=true to log everything that is reported. */
    private static final boolean DEBUG = Boolean.getBoolean("kskills.debugActivities");

    public static void report(Player who, Activity activity, Object id, double amount) {
        // machines act through fake players: only real ones learn
        if (!(who instanceof ServerPlayer player) || who instanceof FakePlayer || player.connection == null || amount <= 0) return;
        String name = id == null ? null : id.toString();
        int[] total = new int[1];
        SkillsAPI.updateExperienceSources(player, ActivitySource.class, source -> {
            int xp = source.pay(player, activity, name, amount);
            total[0] += xp;
            return xp;
        });
        if (DEBUG) KSkillsPerks.LOGGER.info("activity {} by {}: id {}, amount {} -> {} xp", activity.id, player.getScoreboardName(), name, amount, total[0]);
    }

    public static void report(Player who, Activity activity, Object id) {
        report(who, activity, id, 1);
    }
}
