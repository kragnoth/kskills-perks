package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.kragnoth.kskillsperks.config.PerksConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Thief 1-3: sneak and use an empty hand on a mob to take one thing it wears or holds. A failed try is noticed. */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class ThiefPerk {
    private ThiefPerk() { }

    public static final TagKey<EntityType<?>> CANNOT_ROB = TagKey.create(Registries.ENTITY_TYPE, KSkillsPerks.id("cannot_rob"));
    public static final TagKey<Item> CANNOT_STEAL = TagKey.create(Registries.ITEM, KSkillsPerks.id("cannot_steal"));
    private static final String ROBBED = "kskills_perks:robbed";
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
    /** Game time from which a player who got caught may try again. */
    private static final Map<UUID, Long> READY = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive() || player.isSpectator()
                || !player.getMainHandItem().isEmpty() || !(event.getTarget() instanceof Mob mob) || !mob.isAlive()
                || !PerkManager.has(player, Perk.THIEF)) return;
        // The client can't see drop chances or whether the mob was robbed before: the server decides.
        if (player instanceof ServerPlayer thief && !attempt(thief, mob)) return;
        if (stealableOnClient(player, mob)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static boolean stealableOnClient(Player player, Mob mob) {
        if (!player.level().isClientSide()) return true;
        for (EquipmentSlot slot : SLOTS) if (!mob.getItemBySlot(slot).isEmpty()) return true;
        return false;
    }

    /** One try. False when there is nothing to take, so the click does what it normally does. */
    private static boolean attempt(ServerPlayer player, Mob mob) {
        List<EquipmentSlot> slots = stealable(mob);
        if (slots.isEmpty()) return false;
        if (PerksConfig.THIEF_ONE_PER_MOB.get() && mob.getPersistentData().contains(ROBBED)) {
            say(player, Component.translatable("kskills_perks.thief.robbed", mob.getDisplayName()).withStyle(ChatFormatting.GRAY));
            return true;
        }
        long now = player.level().getGameTime(), ready = READY.getOrDefault(player.getUUID(), 0L);
        if (now < ready) {
            say(player, Component.translatable("kskills_perks.thief.wait", (ready - now + 19) / 20).withStyle(ChatFormatting.GRAY));
            return true;
        }
        if (player.getRandom().nextDouble() >= PerksConfig.doubleAt(PerksConfig.THIEF_CHANCE.get(), PerkManager.level(player, Perk.THIEF))) {
            READY.put(player.getUUID(), now + PerksConfig.THIEF_COOLDOWN.get() * 20L);
            caught(player, mob);
            return true;
        }
        EquipmentSlot slot = slots.get(player.getRandom().nextInt(slots.size()));
        ItemStack loot = mob.getItemBySlot(slot).copy();
        mob.setItemSlot(slot, ItemStack.EMPTY);
        mob.getPersistentData().putBoolean(ROBBED, true);
        say(player, Component.translatable("kskills_perks.thief.stole", loot.getHoverName()).withStyle(ChatFormatting.GREEN));
        sound(player, SoundEvents.ITEM_PICKUP);
        if (!player.getInventory().add(loot)) player.drop(loot, false);
        return true;
    }

    private static void caught(ServerPlayer player, Mob mob) {
        say(player, Component.translatable("kskills_perks.thief.caught", mob.getDisplayName()).withStyle(ChatFormatting.RED));
        sound(player, SoundEvents.VILLAGER_NO);
        if (player.isCreative()) return;
        mob.setLastHurtByMob(player);
        mob.setTarget(player);
        if (mob instanceof AbstractPiglin) PiglinAi.angerNearbyPiglins(player.level(), player, true);
    }

    /** What can be taken: never from bosses or pets, and nothing that could never drop either (a villager's shown offer, gear a pack protects). */
    public static List<EquipmentSlot> stealable(Mob mob) {
        List<EquipmentSlot> out = new ArrayList<>();
        if (mob.typeHolder().is(CANNOT_ROB) || mob instanceof OwnableEntity o && o.getOwnerReference() != null) return out;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mob.getItemBySlot(slot);
            if (!stack.isEmpty() && !stack.is(CANNOT_STEAL) && mob.getDropChances().byEquipment(slot) > 0
                    && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) out.add(slot);
        }
        return out;
    }

    private static void say(ServerPlayer player, Component text) {
        player.sendOverlayMessage(text);
    }

    private static void sound(ServerPlayer player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 0.6f, 1f);
    }

    public static void forget(UUID player) {
        READY.remove(player);
    }
}
