package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

/** A key switches the reach that skills give off and on. Reach from gear and other mods stays. */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class ReachToggle {
    private ReachToggle() { }

    private static final Identifier OFF = KSkillsPerks.id("reach_off");
    private static final List<Holder<Attribute>> REACH = List.of(Attributes.BLOCK_INTERACTION_RANGE, Attributes.ENTITY_INTERACTION_RANGE);

    public static void toggle(ServerPlayer p) {
        if (REACH.stream().allMatch(a -> fromSkills(p, a) == 0)) {
            p.sendOverlayMessage(Component.literal("No skill gives you extra reach yet.").withStyle(ChatFormatting.GRAY));
            return;
        }
        boolean off = !p.getData(ModAttachments.REACH_OFF);
        p.setData(ModAttachments.REACH_OFF, off);
        update(p);
        p.sendOverlayMessage(off ? Component.literal("Extra Reach: OFF").withStyle(ChatFormatting.RED)
                : Component.literal("Extra Reach: ON").withStyle(ChatFormatting.GREEN));
    }

    /** Puffish Skills adds every attribute reward as its own modifier in its own namespace. */
    private static double fromSkills(ServerPlayer p, Holder<Attribute> attribute) {
        var instance = p.getAttribute(attribute);
        return instance == null ? 0 : instance.getModifiers().stream()
                .filter(m -> m.id().getNamespace().equals("puffish_skills") && m.operation() == AttributeModifier.Operation.ADD_VALUE)
                .mapToDouble(AttributeModifier::amount).sum();
    }

    /** A counterweight as large as what the skills give; follows skills learned or reset later. */
    public static void update(ServerPlayer p) {
        boolean off = p.getData(ModAttachments.REACH_OFF);
        for (var attribute : REACH) {
            var instance = p.getAttribute(attribute);
            if (instance == null) continue;
            double want = off ? -fromSkills(p, attribute) : 0;
            var now = instance.getModifier(OFF);
            if ((now == null ? 0 : now.amount()) == want) continue;
            instance.removeModifier(OFF);
            if (want != 0) instance.addTransientModifier(new AttributeModifier(OFF, want, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && p.tickCount % 10 == 0) update(p);
    }
}
