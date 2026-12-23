package com.kragnoth.kskillsperks.client.ponder;

import com.kragnoth.kskillsperks.KSkillsPerks;
import net.createmod.ponder.api.client.registration.PonderPlugin;
import net.createmod.ponder.api.client.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.client.PonderIndex;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;

/**
 * Ponder scenes for other mods' items (Thaumaturge first), shown with "Hold [W] to Ponder" on the item's tooltip,
 * in JEI and in the inventory, the same way Create's own items work.
 * Only touched when the Ponder library (bundled with Create 6) is loaded; scene text lives in en_us.json under
 * kskills_perks.ponder.<scene>.header / .text_N, schematics under assets/kskills_perks/ponder/.
 */
public final class KPonderPlugin implements PonderPlugin {

    /** Called from client setup only when the "ponder" mod is present. */
    public static void register() {
        PonderIndex.addPlugin(new KPonderPlugin());
    }

    @Override
    public String getModId() {
        return KSkillsPerks.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        if (ModList.get().isLoaded("thaumaturge")) {
            ThaumaturgeScenes.register(helper);
        }
    }
}
