package com.kragnoth.kskillsperks.xp;

import com.kragnoth.kskillsperks.KSkillsPerks;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.StatAwardEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

/** Activities that need no other mod. Blocks are reported by TradePerks, which already follows what is placed. */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class ActivityEvents {
    private ActivityEvents() { }

    @SubscribeEvent
    public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        var id = event.getAdvancement().id();
        if (!id.getPath().startsWith("recipes/")) Activities.report(event.getEntity(), Activity.ADVANCEMENT, id);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onStat(StatAwardEvent event) {
        // vanilla's own rise every tick (distance, time) and have an experience source already
        if (event.getStat().getType() == Stats.CUSTOM && event.getStat().getValue() instanceof Identifier id && !id.getNamespace().equals("minecraft")) {
            Activities.report(event.getEntity(), Activity.STAT, id, event.getValue());
        }
    }
}
