package com.kragnoth.kskillsperks.compat;

import com.kragnoth.cultivar.api.event.CropEvent;
import com.kragnoth.cultivar.api.genetics.Genome;
import com.kragnoth.kskillsperks.perk.FarmPerks;
import com.kragnoth.kskillsperks.xp.Activities;
import com.kragnoth.kskillsperks.xp.Activity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;

import java.util.List;

/** Cog & Cultivar: harvests in place, sowing and discoveries. Only loaded with the mod. Broken field crops are ordinary drops. */
public final class CultivarActivities {
    private CultivarActivities() { }

    public static void register(IEventBus bus) {
        bus.addListener(CultivarActivities::onHarvest);
        bus.addListener(CultivarActivities::onPlant);
        bus.addListener(CultivarActivities::onDiscover);
    }

    private static String species(Genome genome) {
        return genome.species().unwrapKey().map(k -> k.identifier().toString()).orElse("cultivar:unknown");
    }

    private static void onHarvest(CropEvent.Harvested event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || event.getDrops().isEmpty()) return;
        FarmPerks.harvested(p, species(event.getGenome())).ifPresent(times ->
                event.getDrops().addAll(List.copyOf(event.getDrops()).stream().filter(s -> !FarmPerks.isSeed(s)).map(ItemStack::copy).toList()));
    }

    private static void onPlant(CropEvent.Planted event) {
        if (event.getStage() == 0 && event.getPlayer() instanceof ServerPlayer p) {
            event.setStage(FarmPerks.startAge(p, event.getGenome().species().value().matureStage()));
        }
    }

    private static void onDiscover(CropEvent.Discovered event) {
        event.getPlants().forEach(plant -> Activities.report(event.getPlayer(), Activity.PLANT_DISCOVERED, plant.identifier()));
    }
}
