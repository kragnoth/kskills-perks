package com.kragnoth.kskillsperks.compat;

import com.kragnoth.kskillsperks.mixin.thaumaturge.InfusionMatrixAccessor;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import com.leclowndu93150.thaumaturge.api.crucible.CrucibleEvent;
import com.leclowndu93150.thaumaturge.api.entity.trait.MobTraits;
import com.leclowndu93150.thaumaturge.api.infusion.InfusionCraftedEvent;
import com.leclowndu93150.thaumaturge.api.research.ResearchEvent;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellCastEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** What Thaumaturge announces itself; the rest comes from mixin/thaumaturge. Only loaded with the mod. */
public final class ThaumaturgeActivities {
    private ThaumaturgeActivities() { }

    private static final TagKey<EntityType<?>> TAINTED = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("thaumaturge:tainted"));
    /** Only the event before a cast knows the cost, only the one after knows it happened. */
    private static final Map<LivingEntity, Float> CASTING = new WeakHashMap<>();

    public static void register(IEventBus bus) {
        // lowest: another mod may still cancel these
        bus.addListener(EventPriority.LOWEST, (ResearchEvent.StageAdvanced e) -> Activities.report(e.player(), Activity.RESEARCH_STAGE, e.research(), Math.max(1, e.newStage())));
        bus.addListener(EventPriority.LOWEST, (ResearchEvent.Completed e) -> Activities.report(e.player(), Activity.RESEARCH_COMPLETED, e.research()));
        bus.addListener((CrucibleEvent.Crafted e) -> Activities.report(e.getPlayer(), Activity.CRUCIBLE_CRAFT, item(e.getResult()), Math.max(1, e.getConsumed().totalAmount())));
        bus.addListener(ThaumaturgeActivities::onInfusion);
        bus.addListener(EventPriority.LOWEST, (SpellCastEvent.Pre e) -> {
            if (e.caster() instanceof ServerPlayer) CASTING.put(e.caster(), e.visCost());
        });
        bus.addListener((SpellCastEvent.Post e) -> {
            Float cost = CASTING.remove(e.caster());
            if (cost != null && e.caster() instanceof ServerPlayer p) Activities.report(p, Activity.SPELL_CAST, null, cost);
        });
        bus.addListener(EventPriority.LOWEST, (LivingDeathEvent e) -> {
            LivingEntity mob = e.getEntity();
            if (e.getSource().getEntity() instanceof ServerPlayer p && (mob.is(TAINTED) || MobTraits.isTainted(mob))) {
                Activities.report(p, Activity.TAINT_KILL, BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()), mob.getMaxHealth());
            }
        });
    }

    private static void onInfusion(InfusionCraftedEvent e) {
        if (e.getPlayer() == null) return;
        double essentia = 1;
        if (e.getLevel().getBlockEntity(e.getMatrixPos()) instanceof InfusionMatrixAccessor matrix && matrix.kskills$job() != null) {
            essentia = Math.max(1, matrix.kskills$job().quotedEssentia().totalAmount());
        }
        Activities.report(e.getPlayer(), Activity.INFUSION_CRAFT, item(e.getResult()), essentia);
    }

    private static Identifier item(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }
}
