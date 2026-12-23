package com.kragnoth.kskillsperks.compat;

import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.spiritus.PlayerSpiritusHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

/** NeoVitae, when it is installed. */
public final class NeoVitaeCompat {
    private NeoVitaeCompat() { }

    private static final boolean LOADED = ModList.get().isLoaded("neovitae");

    /** Adds EV to the player's Anima (soul network), up to cap. */
    public static void addEV(ServerPlayer player, int amount, int cap) {
        if (LOADED && amount > 0) Impl.addEV(player, amount, cap);
    }

    /** Fills the Spiritus gems the player carries. */
    public static void addRawSpiritus(ServerPlayer player, double amount) {
        if (LOADED && amount > 0) Impl.addRawSpiritus(player, amount);
    }

    /** NeoVitae's classes are only touched from here. */
    private static final class Impl {
        static void addEV(ServerPlayer player, int amount, int cap) {
            var anima = NeoVitaeAPI.getInstance().getAnima(player.getUUID());
            if (anima != null) anima.add(AnimaTicket.create(amount), cap);
        }

        static void addRawSpiritus(ServerPlayer player, double amount) {
            PlayerSpiritusHandler.addSpiritus(SpiritusType.RAW, player, amount);
        }
    }
}
