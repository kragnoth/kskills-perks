package com.kragnoth.kskillsperks.xp;

import com.kragnoth.kskillsperks.KSkillsPerks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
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
}
