package com.kragnoth.kskillsperks.compat.create;

import com.kragnoth.kskillsperks.config.PerksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * create_flux: Create machines release Thaumaturge flux when they process configured recipes.
 * Server thread only. Position comes from the Create block entity currently ticking (SmartBlockEntityTicker), the recipe
 * id from the server's RecipeManager (recipes are plain objects in 1.21; ids live on their holders). Thaumaturge is
 * reached by reflection (AuraHelper.addFlux), so neither mod is needed at compile time beyond Create's mixin targets.
 */
public final class CreateFlux {
    private CreateFlux() {}

    private static final ThreadLocal<Ctx> CTX = new ThreadLocal<>();
    private static final ThreadLocal<int[]> IN_BASIN = ThreadLocal.withInitial(() -> new int[1]);

    private record Ctx(Level level, BlockPos pos, Ctx prev) {}
    private record Rule(String id, boolean prefix, float flux) {}

    // ---- machine context -----------------------------------------------------------------------------------------
    public static void enter(Level level, BlockPos pos) {
        if (level instanceof ServerLevel) CTX.set(new Ctx(level, pos.immutable(), CTX.get()));
    }

    public static void exit() {
        Ctx c = CTX.get();
        if (c != null) { if (c.prev == null) CTX.remove(); else CTX.set(c.prev); }
    }

    public static void basinEnter() { IN_BASIN.get()[0]++; }
    public static void basinExit() { IN_BASIN.get()[0]--; }

    /** A recipe rolled its outputs (all machines but the basin, which is counted on a successful apply). */
    public static void onRoll(Object recipe) {
        if (IN_BASIN.get()[0] > 0) return;
        Ctx c = CTX.get();
        if (c == null) return;                    // no machine ticking: hand application, JEI, etc.
        onCraft(c.level, c.pos, (Recipe<?>) recipe);
    }

    public static void onCraft(Level level, BlockPos pos, Recipe<?> recipe) {
        if (!(level instanceof ServerLevel sl) || !PerksConfig.CF_ENABLED.get()) return;
        ResourceLocation id = idOf(sl, recipe);
        if (id == null) return;
        float flux = fluxFor(id.toString());
        if (flux > 0) addFlux(level, pos, flux);
    }

    // ---- recipe ids ----------------------------------------------------------------------------------------------
    private static RecipeManager idManager;
    private static Map<Recipe<?>, ResourceLocation> ids = new IdentityHashMap<>();

    private static ResourceLocation idOf(ServerLevel level, Recipe<?> recipe) {
        RecipeManager rm = level.getServer().getRecipeManager();
        if (rm != idManager) {                    // first use, or a /reload swapped the manager
            Map<Recipe<?>, ResourceLocation> m = new IdentityHashMap<>();
            for (RecipeHolder<?> h : rm.getRecipes()) m.put(h.value(), h.id());
            ids = m;
            idManager = rm;
        }
        return ids.get(recipe);
    }

    // ---- rules ---------------------------------------------------------------------------------------------------
    private static List<? extends String> rulesSource;
    private static List<Rule> rules = List.of();

    private static float fluxFor(String id) {
        List<? extends String> src = PerksConfig.CF_RECIPES.get();
        if (src != rulesSource) {                 // config (re)loaded
            List<Rule> r = new ArrayList<>();
            for (String s : src) {
                int eq = s.lastIndexOf('=');
                if (eq <= 0) continue;
                String key = s.substring(0, eq).trim();
                try {
                    float f = Float.parseFloat(s.substring(eq + 1).trim());
                    boolean prefix = key.endsWith("*");
                    r.add(new Rule(prefix ? key.substring(0, key.length() - 1) : key, prefix, f));
                } catch (NumberFormatException ignored) {}
            }
            rules = r;
            rulesSource = src;
        }
        for (Rule r : rules) if (r.prefix ? id.startsWith(r.id) : id.equals(r.id)) return r.flux;
        return 0;
    }

    // ---- Thaumaturge ---------------------------------------------------------------------------------------------
    private static boolean thaumLooked;
    private static Method addFlux;

    private static void addFlux(Level level, BlockPos pos, float amount) {
        if (!thaumLooked) {
            thaumLooked = true;
            try {
                addFlux = Class.forName("com.leclowndu93150.thaumaturge.api.aura.AuraHelper")
                        .getMethod("addFlux", Level.class, BlockPos.class, float.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                addFlux = null;                   // Thaumaturge not installed: feature does nothing
            }
        }
        if (addFlux == null) return;
        try {
            addFlux.invoke(null, level, pos, amount);
        } catch (ReflectiveOperationException e) {
            addFlux = null;
        }
    }
}
