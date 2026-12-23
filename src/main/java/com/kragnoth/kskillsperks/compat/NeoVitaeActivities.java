package com.kragnoth.kskillsperks.compat;

import com.breakinblocks.neovitae.common.event.AlchemyArrayCraftEvent;
import com.breakinblocks.neovitae.common.event.AraVitaeCraftEvent;
import com.breakinblocks.neovitae.common.event.ImperfectRitualEvent;
import com.breakinblocks.neovitae.common.event.RitualEvent;
import com.breakinblocks.neovitae.common.event.SentientArmourEvent;
import com.breakinblocks.neovitae.common.item.BloodOrbItem;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** What NeoVitae announces itself; the rest comes from mixin/neovitae. Only loaded with the mod. */
public final class NeoVitaeActivities {
    private NeoVitaeActivities() { }

    /** Altar -> who put the item on it by hand. */
    private static final Map<GlobalPos, UUID> OFFERINGS = new HashMap<>();

    public static void register(IEventBus bus) {
        bus.addListener((RitualEvent.Activated e) -> Activities.report(e.getPlayer(), Activity.RITUAL_ACTIVATED, e.getRitual().getName(), Math.max(1, e.getRitual().getActivationCost())));
        bus.addListener((ImperfectRitualEvent.Activated e) -> Activities.report(e.getPlayer(), Activity.IMPERFECT_RITUAL, e.getRitual().getName(), Math.max(1, e.getActivationCost())));
        bus.addListener((SentientArmourEvent.LevelUp e) -> Activities.report(e.getWearer(), Activity.SENTIENT_ARMOUR_LEVEL, null, e.getNewLevel()));
        bus.addListener((AlchemyArrayCraftEvent.Crafted e) -> {
            var owner = e.getArray().getOwnerBinding();
            if (owner != null && !owner.isEmpty()) Activities.report(online(e.getLevel(), owner.uuid()), Activity.ARRAY_CRAFT, item(e.getOutput()));
        });
        bus.addListener((AraVitaeCraftEvent.Crafted e) -> {
            if (e.getLevel().isClientSide()) return;
            UUID who = OFFERINGS.remove(GlobalPos.of(e.getLevel().dimension(), e.getPos()));
            if (who != null) Activities.report(online(e.getLevel(), who), Activity.ALTAR_CRAFT, item(e.getOutput()), e.getRecipe().getMinTier() + 1);
        });
        bus.addListener(EventPriority.LOWEST, (LivingDeathEvent e) -> {
            if (e.getSource().getEntity() instanceof ServerPlayer p && !(e.getEntity() instanceof Player) && p.getOffhandItem().getItem() instanceof BloodOrbItem) {
                Activities.report(p, Activity.MOB_SACRIFICE, BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType()), e.getEntity().getMaxHealth());
            }
        });
        bus.addListener((ServerStoppedEvent e) -> OFFERINGS.clear());
    }

    /** Called after a player used the altar: the item on it now is theirs, or it is empty. */
    public static void offered(Player player, Level level, net.minecraft.core.BlockPos pos, boolean holdsItem) {
        GlobalPos altar = GlobalPos.of(level.dimension(), pos.immutable());
        if (holdsItem) OFFERINGS.put(altar, player.getUUID());
        else OFFERINGS.remove(altar);
    }

    public static ServerPlayer online(Level level, UUID id) {
        return level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(id);
    }

    public static Identifier item(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }
}
