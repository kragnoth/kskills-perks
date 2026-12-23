package com.kragnoth.kskillsperks.xp;

import com.kragnoth.kskillsperks.KSkillsPerks;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.puffish.skillsmod.api.SkillsAPI;
import net.puffish.skillsmod.api.calculation.Calculation;
import net.puffish.skillsmod.api.calculation.Variables;
import net.puffish.skillsmod.api.calculation.operation.OperationFactory;
import net.puffish.skillsmod.api.calculation.prototype.BuiltinPrototypes;
import net.puffish.skillsmod.api.calculation.prototype.Prototype;
import net.puffish.skillsmod.api.experience.source.ExperienceSource;
import net.puffish.skillsmod.api.experience.source.ExperienceSourceConfigContext;
import net.puffish.skillsmod.api.experience.source.ExperienceSourceDisposeContext;
import net.puffish.skillsmod.api.json.JsonElement;
import net.puffish.skillsmod.api.json.JsonObject;
import net.puffish.skillsmod.api.util.Problem;
import net.puffish.skillsmod.api.util.Result;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Pufferfish's Skills experience source "kskills_perks:activity": pays for things players do in other mods.
 *
 * <pre>
 * {"type": "kskills_perks:activity", "data": {
 *     "activity": "research_completed",     // see {@link Activity}
 *     "id_prefix": "thaumaturge:",          // optional: only things whose id starts with this
 *     "max_per_minute": 60,                 // optional: cap on experience from this source, per player
 *     "variables": {"n": {"operations": [{"type": "kskills_perks:get_amount"}]}},   // optional
 *     "experience": "10 + n"
 * }}
 * </pre>
 * An activity whose mod isn't installed is accepted and simply never pays, so one tree file works in every pack.
 */
public final class ActivitySource implements ExperienceSource {
    public static final Identifier ID = KSkillsPerks.id("activity");
    private static final Prototype<Data> PROTOTYPE = Prototype.create(ID);

    static {
        PROTOTYPE.registerOperation(KSkillsPerks.id("get_player"), BuiltinPrototypes.PLAYER, OperationFactory.create(Data::player));
        PROTOTYPE.registerOperation(KSkillsPerks.id("get_amount"), BuiltinPrototypes.NUMBER, OperationFactory.create(Data::amount));
    }

    /** What happened: who did it and how much (EV, vis, items, levels... depends on the activity; 1 when there is no amount). */
    public record Data(ServerPlayer player, double amount) { }

    private final Activity activity;
    private final Optional<String> idPrefix;
    private final int maxPerMinute;
    private final Calculation<Data> calculation;
    /** player -> {window start (game time), paid in this window} */
    private final Map<UUID, long[]> paid = new HashMap<>();
    /** player -> fraction not paid yet, so many tiny amounts still add up */
    private final Map<UUID, Double> rest = new HashMap<>();

    private ActivitySource(Activity activity, Optional<String> idPrefix, int maxPerMinute, Calculation<Data> calculation) {
        this.activity = activity;
        this.idPrefix = idPrefix;
        this.maxPerMinute = maxPerMinute;
        this.calculation = calculation;
    }

    public static void register() {
        SkillsAPI.registerExperienceSource(ID, ActivitySource::parse);
    }

    private static Result<ActivitySource, Problem> parse(ExperienceSourceConfigContext context) {
        return context.getData().andThen(JsonElement::getAsObject).andThen(root -> root.noUnused(o -> parse(o, context)));
    }

    private static Result<ActivitySource, Problem> parse(JsonObject root, ExperienceSourceConfigContext context) {
        var problems = new ArrayList<Problem>();
        var name = root.getString("activity").ifFailure(problems::add).getSuccess();
        var activity = name.map(Activity::byId);
        if (name.isPresent() && activity.isEmpty()) {
            problems.add(Problem.message("Unknown activity \"" + name.get() + "\". Known: " + Activity.ids()));
        }
        var prefix = root.get("id_prefix").getSuccess().flatMap(e -> e.getAsString().ifFailure(problems::add).getSuccess());
        int max = root.get("max_per_minute").getSuccess().flatMap(e -> e.getAsInt().ifFailure(problems::add).getSuccess()).orElse(0);
        var variables = root.get("variables").getSuccess()
                .flatMap(el -> Variables.parse(el, PROTOTYPE, context).ifFailure(problems::add).getSuccess())
                .orElseGet(() -> Variables.create(Map.of()));
        var calculation = root.get("experience")
                .andThen(el -> Calculation.parse(el, variables, context))
                .ifFailure(problems::add).getSuccess();
        if (!problems.isEmpty()) return Result.failure(Problem.combine(problems));
        return Result.success(new ActivitySource(activity.orElseThrow(), prefix, max, calculation.orElseThrow()));
    }

    int pay(ServerPlayer player, Activity what, String id, double amount) {
        if (what != activity) return 0;
        if (idPrefix.isPresent() && (id == null || !id.startsWith(idPrefix.get()))) return 0;
        double xp = calculation.evaluate(new Data(player, amount));
        if (!(xp > 0)) return 0;
        UUID who = player.getUUID();
        xp += rest.getOrDefault(who, 0.0);
        int whole = (int) Math.min(xp, 1_000_000);
        rest.put(who, Math.min(1.0, xp - whole));
        if (maxPerMinute > 0 && whole > 0) {
            long now = player.level().getGameTime();
            long[] w = paid.computeIfAbsent(who, u -> new long[]{now, 0});
            if (now - w[0] >= 1200 || now < w[0]) { w[0] = now; w[1] = 0; }
            whole = (int) Math.min(whole, maxPerMinute - w[1]);
            w[1] += whole;
        }
        return whole;
    }

    @Override
    public void dispose(ExperienceSourceDisposeContext context) {
        paid.clear();
        rest.clear();
    }
}
