package com.kragnoth.kskillsperks.marauders;

import com.kragnoth.kskillsperks.config.PerksConfig;
import com.kragnoth.kskillsperks.config.Val;
import com.kragnoth.kskillsperks.mixin.MobAccessor;
import com.kragnoth.kskillsperks.mixin.NearestAttackableTargetGoalAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;

/**
 * Marauders (1.4.0): optional behaviour that makes zombie-type mobs read as living raiders (Gearwright's Incursions
 * reskins zombies, husks and drowned as human marauders). Every switch is in [marauders] and defaults to off, so a
 * pack that doesn't turn them on sees vanilla zombies. Applies to the entity types in marauders.mobs.
 *   no_sunburn           - they don't catch fire in daylight (ZombieMixin.isSunSensitive)
 *   no_water_conversion  - zombies don't become drowned, husks don't become zombies (Zombie/HuskMixin.convertsInWater)
 *   no_villager_infection - villagers killed by zombies die instead of becoming zombie villagers
 *   ignore_villagers     - they don't go after villagers unprovoked (the villager target goal is removed)
 *   no_chicken_jockeys   - babies don't spawn riding chickens
 */
public final class Marauders {
    private Marauders() { }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Marauders::onConvert);
        NeoForge.EVENT_BUS.addListener(Marauders::onJoin);
    }

    /** Config read that is safe before the config has loaded (false until then). */
    private static boolean on(Val<Boolean> v) {
        try { return v.get(); } catch (IllegalStateException e) { return false; }
    }

    public static boolean isMarauder(Entity e) {
        try {
            return PerksConfig.MARAUDER_MOBS.get().contains(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
        } catch (IllegalStateException ex) {
            return false;
        }
    }

    public static boolean noSunburn(Entity e) { return on(PerksConfig.MARAUDER_NO_SUNBURN) && isMarauder(e); }

    public static boolean noWaterConversion(Entity e) { return on(PerksConfig.MARAUDER_NO_WATER_CONVERSION) && isMarauder(e); }

    private static void onConvert(LivingConversionEvent.Pre event) {
        if (event.getOutcome() == EntityType.ZOMBIE_VILLAGER && event.getEntity() instanceof AbstractVillager
                && on(PerksConfig.MARAUDER_NO_VILLAGER_INFECTION)) {
            event.setCanceled(true);
        }
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Zombie z) || !isMarauder(z)) return;
        if (on(PerksConfig.MARAUDER_IGNORE_VILLAGERS)) {
            ((MobAccessor) z).kskills$targetSelector().removeAllGoals(g -> g instanceof NearestAttackableTargetGoal<?> t
                    && AbstractVillager.class.isAssignableFrom(((NearestAttackableTargetGoalAccessor) t).kskills$targetType()));
        }
        if (on(PerksConfig.MARAUDER_NO_CHICKEN_JOCKEYS) && z.getVehicle() instanceof Chicken c && c.isChickenJockey()) {
            z.stopRiding();
            c.discard();
        }
    }
}
