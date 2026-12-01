package com.kragnoth.kskillsperks.client.ponder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

/**
 * Thaumaturge ponders (Gearwright's Incursions, "Relearning the Old Ways"). Facts from the Thaumaturge 1.1.1 jar:
 * salis mundus dust triggers (bookshelf -> Thaumonomicon, crafting table -> arcane workbench, cauldron -> crucible),
 * the research table (two wooden tables + scribing tools; the extension sits clockwise of the main block), the crucible
 * guide (heat, water, boil, ingredients, catalyst; sneak-use empties it), the infusion_altar blueprint (pedestal, arcane
 * stone two high at the corners -> pillars, matrix two above the pedestal) and the essentia smelter.
 * Text order here must match the text_N keys in en_us.json (one key per text() call, counted per scene).
 */
public final class ThaumaturgeScenes {
    private ThaumaturgeScenes() { }

    static final String T = "thaumaturge:";

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(rl(T + "salis_mundus"), rl(T + "thaumonomicon"), rl(T + "arcane_workbench"))
                .addStoryBoard("thaumaturge/salis_mundus", ThaumaturgeScenes::salis);
        helper.forComponents(rl(T + "research_table"), rl(T + "scribing_tools"), rl(T + "table_wood"))
                .addStoryBoard("thaumaturge/research_table", ThaumaturgeScenes::researchTable);
        helper.forComponents(rl(T + "crucible"))
                .addStoryBoard("thaumaturge/crucible", ThaumaturgeScenes::crucible);
        helper.forComponents(rl(T + "infusion_matrix"), rl(T + "pedestal_arcane"), rl(T + "stone_arcane"))
                .addStoryBoard("thaumaturge/infusion_altar", ThaumaturgeScenes::infusionAltar);
        helper.forComponents(rl(T + "smelter_basic"), rl(T + "alembic"))
                .addStoryBoard("thaumaturge/essentia_smelter", ThaumaturgeScenes::smelter);
    }

    // ------------------------------------------------------------------ scenes

    /** 7x7: bookshelf (1,1,3), crafting table (3,1,3), cauldron (5,1,3). */
    static void salis(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thaum_salis", "Salis Mundus: the First Transmutations");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(10);
        BlockPos shelf = util.grid().at(1, 1, 3), table = util.grid().at(3, 1, 3), cauldron = util.grid().at(5, 1, 3);
        scene.world().showSection(util.select().position(shelf), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(table), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(cauldron), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90).text("Salis Mundus is ground from three different vis crystals, redstone, a bowl and flint. Sprinkled on the right block, it transmutes it.")
                .pointAt(util.vector().topOf(table)).placeNearTarget().attachKeyFrame();
        scene.idle(100);

        ItemStack salis = item(T + "salis_mundus");
        scene.overlay().showControls(util.vector().topOf(shelf), Pointing.DOWN, 40).rightClick().withItem(salis);
        scene.idle(20);
        scene.world().setBlock(shelf, Blocks.AIR.defaultBlockState(), true);
        scene.world().createItemEntity(util.vector().centerOf(shelf), util.vector().of(0, 0.2, 0), item(T + "thaumonomicon"));
        scene.idle(10);
        scene.overlay().showText(80).text("A bookshelf becomes the Thaumonomicon, once a strange dream has shown you how.")
                .pointAt(util.vector().centerOf(shelf)).placeNearTarget().attachKeyFrame();
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(table), Pointing.DOWN, 40).rightClick().withItem(salis);
        scene.idle(20);
        scene.world().setBlock(table, state(T + "arcane_workbench"), true);
        scene.effects().indicateSuccess(table);
        scene.overlay().showText(80).text("A crafting table becomes an Arcane Workbench, once the book has taught you its First Steps.")
                .pointAt(util.vector().topOf(table)).placeNearTarget().attachKeyFrame();
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(cauldron), Pointing.DOWN, 40).rightClick().withItem(salis);
        scene.idle(20);
        scene.world().setBlock(cauldron, state(T + "crucible"), true);
        scene.effects().indicateSuccess(cauldron);
        scene.overlay().showText(80).text("A cauldron becomes a Crucible, once you have researched alchemy.")
                .pointAt(util.vector().topOf(cauldron)).placeNearTarget().attachKeyFrame();
        scene.idle(90);
        scene.overlay().showText(90).text("Without the research the dust only sparkles. The Thaumonomicon lists what each step needs.")
                .independent(40);
        scene.idle(100);
    }

    /** 5x5: two wooden tables at (2,1,2) and (3,1,2); the main block at (3,1,2) facing south, extension at (2,1,2). */
    static void researchTable(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thaum_research_table", "The Research Table");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        BlockPos main = util.grid().at(3, 1, 2), ext = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().fromTo(2, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(70).text("Place two wooden tables side by side.")
                .pointAt(util.vector().topOf(ext)).placeNearTarget().attachKeyFrame();
        scene.idle(80);
        scene.overlay().showControls(util.vector().topOf(main), Pointing.DOWN, 40).rightClick().withItem(item(T + "scribing_tools"));
        scene.idle(20);
        scene.world().setBlock(main, state(T + "research_table", "facing", "south", "part", "main"), true);
        scene.world().setBlock(ext, state(T + "research_table", "facing", "south", "part", "ext"), false);
        scene.effects().indicateSuccess(main);
        scene.overlay().showText(80).text("Right-click one with Scribing Tools and the pair becomes a Research Table.")
                .pointAt(util.vector().topOf(main)).placeNearTarget().attachKeyFrame();
        scene.idle(90);
        scene.overlay().showText(90).text("Research notes come from the Thaumonomicon: click a theory there with paper and ink in your inventory.")
                .pointAt(util.vector().topOf(main)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
        scene.overlay().showText(100).text("Solve a note on the table by linking its aspects across the hex grid. Each aspect placed costs a research point; scanning things with the Thaumometer earns them.")
                .pointAt(util.vector().topOf(ext)).placeNearTarget().attachKeyFrame();
        scene.idle(110);
    }

    /** 5x5: lava under the crucible at (2,0,2), crucible at (2,1,2). */
    static void crucible(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thaum_crucible", "Crucible Alchemy");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        BlockPos pot = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().position(pot), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(80).text("Set the Crucible over heat: lava, fire or a nitor.")
                .pointAt(util.vector().blockSurface(pot, Direction.DOWN)).placeNearTarget().attachKeyFrame();
        scene.idle(90);
        scene.overlay().showControls(util.vector().topOf(pot), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(net.minecraft.world.item.Items.WATER_BUCKET));
        scene.idle(10);
        scene.overlay().showText(70).text("Fill it with water and wait for it to boil.")
                .pointAt(util.vector().topOf(pot)).placeNearTarget().attachKeyFrame();
        scene.idle(80);
        Vec3 above = util.vector().topOf(pot).add(0, 1.5, 0);
        scene.world().createItemEntity(above, Vec3.ZERO, new ItemStack(net.minecraft.world.item.Items.REDSTONE));
        scene.idle(10);
        scene.world().createItemEntity(above, Vec3.ZERO, new ItemStack(net.minecraft.world.item.Items.DIRT));
        scene.idle(10);
        scene.overlay().showText(90).text("Items dropped in boil down into the essentia they hold. Goggles of Revealing show what is in the pot.")
                .pointAt(util.vector().topOf(pot)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
        scene.world().createItemEntity(above, Vec3.ZERO, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
        scene.idle(20);
        scene.world().createItemEntity(util.vector().topOf(pot), util.vector().of(0.05, 0.3, 0.05), item(T + "ingot_thaumium"));
        scene.effects().indicateSuccess(pot);
        scene.overlay().showText(90).text("Then add the catalyst. With Praecantatio and Terra in the pot, an iron ingot comes out as Thaumium.")
                .pointAt(util.vector().topOf(pot)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
        scene.overlay().showControls(util.vector().topOf(pot), Pointing.DOWN, 40).rightClick().whileSneaking();
        scene.overlay().showText(90).text("Sneak and right-click with an empty hand to empty it. Spare essentia turns to flux, so measure carefully.")
                .pointAt(util.vector().topOf(pot)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
    }

    /** 7x7: centre pedestal (3,1,3), arcane stone at the 3x3 corners on y1-2, matrix at (3,3,3), outer pedestals on the ring. */
    static void infusionAltar(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thaum_infusion_altar", "The Infusion Altar");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        scene.idle(10);
        BlockPos centre = util.grid().at(3, 1, 3), matrix = util.grid().at(3, 3, 3);
        scene.world().showSection(util.select().position(centre), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(70).text("The altar starts with an Arcane Pedestal in the middle...")
                .pointAt(util.vector().topOf(centre)).placeNearTarget().attachKeyFrame();
        scene.idle(80);
        int[][] corners = {{2, 2}, {4, 2}, {2, 4}, {4, 4}};
        for (int[] c : corners) {
            scene.world().showSection(util.select().fromTo(c[0], 1, c[1], c[0], 2, c[1]), Direction.DOWN);
            scene.idle(4);
        }
        scene.overlay().showText(70).text("...a column of Arcane Stone two blocks high at each corner around it...")
                .pointAt(util.vector().topOf(2, 2, 2)).placeNearTarget().attachKeyFrame();
        scene.idle(80);
        scene.world().showSection(util.select().position(matrix), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(70).text("...and the Infusion Matrix two blocks above the pedestal.")
                .pointAt(util.vector().centerOf(matrix)).placeNearTarget().attachKeyFrame();
        scene.idle(80);
        scene.overlay().showControls(util.vector().topOf(matrix), Pointing.DOWN, 40).rightClick().withItem(item(T + "salis_mundus"));
        scene.idle(20);
        // infusion_altar blueprint: bottom corner stones become pillars (facing per corner), the upper ones are absorbed
        String[] facing = {"east", "north", "south", "west"};
        for (int i = 0; i < 4; i++) {
            scene.world().setBlock(util.grid().at(corners[i][0], 1, corners[i][1]), state(T + "pillar_arcane", "facing", facing[i]), i == 0);
            scene.world().setBlock(util.grid().at(corners[i][0], 2, corners[i][1]), Blocks.AIR.defaultBlockState(), false);
        }
        scene.effects().indicateSuccess(matrix);
        scene.overlay().showText(80).text("Sprinkle Salis Mundus on the matrix and the stones settle into pillars: the altar is formed.")
                .pointAt(util.vector().centerOf(matrix)).placeNearTarget().attachKeyFrame();
        scene.idle(90);
        scene.world().showSection(util.select().fromTo(0, 1, 0, 6, 1, 6).substract(util.select().fromTo(2, 1, 2, 4, 1, 4)), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90).text("The item to infuse goes on the centre pedestal; the components go on pedestals around the altar.")
                .pointAt(util.vector().topOf(3, 1, 0)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
        scene.overlay().showControls(util.vector().centerOf(matrix), Pointing.DOWN, 40).rightClick().withItem(item(T + "wand"));
        scene.idle(10);
        scene.overlay().showOutline(PonderPalette.GREEN, "altar", util.select().fromTo(2, 1, 2, 4, 3, 4), 80);
        scene.overlay().showText(110).text("Start it with your wand and keep essentia close by in jars. Keep the room symmetrical and tidy, or instability will tidy it for you.")
                .pointAt(util.vector().centerOf(matrix)).placeNearTarget().attachKeyFrame();
        scene.idle(120);
    }

    /** 5x5: smelter (2,1,2) facing south, alembics stacked at (2,2,2) and (2,3,2). */
    static void smelter(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thaum_essentia_smelter", "The Essentia Smelter");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        BlockPos smelter = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().position(smelter), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(80).text("The Essentia Smelter burns items down into essentia: a crucible without the water.")
                .pointAt(util.vector().blockSurface(smelter, Direction.SOUTH)).placeNearTarget().attachKeyFrame();
        scene.idle(90);
        scene.overlay().showControls(util.vector().blockSurface(smelter, Direction.SOUTH), Pointing.RIGHT, 40).rightClick()
                .withItem(new ItemStack(net.minecraft.world.item.Items.COAL));
        scene.idle(15);
        scene.world().setBlock(smelter, state(T + "smelter_basic", "facing", "south", "lit", "true"), false);
        scene.overlay().showText(80).text("Give it fuel, then put the items to melt in its inventory.")
                .pointAt(util.vector().blockSurface(smelter, Direction.SOUTH)).placeNearTarget().attachKeyFrame();
        scene.idle(90);
        scene.world().showSection(util.select().fromTo(2, 2, 2, 2, 3, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90).text("Alembics stacked on top catch the essentia. Draw it off through tubes into warded jars.")
                .pointAt(util.vector().centerOf(2, 3, 2)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
        scene.overlay().showText(90).text("Smelting leaks a little flux into the area. Vents and better smelters leak less.")
                .pointAt(util.vector().topOf(2, 3, 2)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
    }

    // ------------------------------------------------------------------ helpers

    static ResourceLocation rl(String id) {
        return ResourceLocation.parse(id);
    }

    static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(rl(id)));
    }

    /** A block's default state with the given property=value pairs; unknown properties/values are skipped. */
    static BlockState state(String id, String... kv) {
        BlockState s = BuiltInRegistries.BLOCK.get(rl(id)).defaultBlockState();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            Property<?> p = s.getBlock().getStateDefinition().getProperty(kv[i]);
            if (p != null) s = with(s, p, kv[i + 1]);
        }
        return s;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState s, Property<T> p, String v) {
        return p.getValue(v).map(x -> s.setValue(p, x)).orElse(s);
    }
}
