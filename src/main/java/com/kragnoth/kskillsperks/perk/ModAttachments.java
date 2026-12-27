package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/** Per-player data saved with the player (survives relogs and death). */
public final class ModAttachments {
    private ModAttachments() { }

    public static final DeferredRegister<AttachmentType<?>> REGISTER =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, KSkillsPerks.MOD_ID);

    /** Item magnet switched off with the toggle key. */
    public static final Supplier<AttachmentType<Boolean>> MAGNET_OFF = REGISTER.register("magnet_off",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("value")).copyOnDeath().build());

    /** Reach from skills switched off with the toggle key. */
    public static final Supplier<AttachmentType<Boolean>> REACH_OFF = REGISTER.register("reach_off",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("value")).copyOnDeath().build());

    /** Biomes, structures and places already seen (experience for exploring). */
    public static final Supplier<AttachmentType<com.kragnoth.kskillsperks.xp.Discoveries>> DISCOVERIES = REGISTER.register("discoveries",
            () -> AttachmentType.builder(() -> new com.kragnoth.kskillsperks.xp.Discoveries()).serialize(com.kragnoth.kskillsperks.xp.Discoveries.CODEC).copyOnDeath().build());

    /** Perks from quests rather than skills: perk id -> level. */
    public static final Supplier<AttachmentType<java.util.Map<String, Integer>>> GRANTED = REGISTER.register("granted",
            () -> AttachmentType.<java.util.Map<String, Integer>>builder(() -> java.util.Map.of()).serialize(Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("value")).copyOnDeath().build());

    /** Seconds spent beside turning machines, up to Settled In's limit; falls again elsewhere. */
    public static final Supplier<AttachmentType<Integer>> SETTLED = REGISTER.register("settled",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("value")).copyOnDeath().build());

    /** Game time when Last Stand can trigger again. */
    public static final Supplier<AttachmentType<Long>> LAST_STAND_READY = REGISTER.register("last_stand_ready",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("value")).copyOnDeath().build());
}
