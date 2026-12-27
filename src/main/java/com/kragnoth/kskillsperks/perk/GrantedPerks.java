package com.kragnoth.kskillsperks.perk;

import com.kragnoth.kskillsperks.KSkillsPerks;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Perks given outside the skill trees, for quest rewards: /kskills_perks grant|revoke &lt;players&gt; &lt;perk&gt; [level].
 * They are saved with the player. A skill with the same perk still counts; the higher level wins.
 */
@EventBusSubscriber(modid = KSkillsPerks.MOD_ID)
public final class GrantedPerks {
    private GrantedPerks() { }

    private static final String SOURCE = "granted";
    private static final DynamicCommandExceptionType UNKNOWN = new DynamicCommandExceptionType(id -> Component.literal("Unknown perk " + id));

    /** Level 0 takes the perk away. */
    public static void set(ServerPlayer p, Perk perk, int level) {
        Map<String, Integer> granted = new HashMap<>(p.getData(ModAttachments.GRANTED));
        if (level > 0) granted.put(perk.id, level);
        else granted.remove(perk.id);
        p.setData(ModAttachments.GRANTED, Map.copyOf(granted));
        PerkManager.set(p, perk, SOURCE, level, true);
    }

    /** Puts saved perks back when the player joins. */
    static void restore(ServerPlayer p) {
        p.getData(ModAttachments.GRANTED).forEach((id, level) -> {
            Perk perk = Perk.byId(id);
            if (perk != null) PerkManager.set(p, perk, SOURCE, level, false);
        });
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(KSkillsPerks.MOD_ID).requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("grant").then(Commands.argument("players", EntityArgument.players())
                        .then(Commands.argument("perk", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Perk.values()).map(x -> x.id), b))
                                .executes(c -> run(c, 1))
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 3))
                                        .executes(c -> run(c, IntegerArgumentType.getInteger(c, "level")))))))
                .then(Commands.literal("revoke").then(Commands.argument("players", EntityArgument.players())
                        .then(Commands.argument("perk", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Perk.values()).map(x -> x.id), b))
                                .executes(c -> run(c, 0))))));
    }

    private static int run(CommandContext<CommandSourceStack> c, int level) throws CommandSyntaxException {
        String id = StringArgumentType.getString(c, "perk");
        Perk perk = Perk.byId(id);
        if (perk == null) throw UNKNOWN.create(id);
        var players = EntityArgument.getPlayers(c, "players");
        for (ServerPlayer p : players) set(p, perk, level);
        c.getSource().sendSuccess(() -> Component.literal((level > 0 ? "Granted " : "Revoked ") + id + " for " + players.size() + " player(s)"), true);
        return players.size();
    }
}
