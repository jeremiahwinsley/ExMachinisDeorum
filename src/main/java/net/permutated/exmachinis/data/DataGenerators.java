package net.permutated.exmachinis.data;

import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.permutated.exmachinis.ExMachinis;
import net.permutated.exmachinis.data.client.BlockStates;
import net.permutated.exmachinis.data.client.Languages;
import net.permutated.exmachinis.data.server.Advancements;
import net.permutated.exmachinis.data.server.BlockLoot;
import net.permutated.exmachinis.data.server.BlockTags;
import net.permutated.exmachinis.data.server.CraftingRecipes;
import net.permutated.exmachinis.data.server.ItemTags;

import java.util.Collections;
import java.util.List;

@EventBusSubscriber(modid = ExMachinis.MODID, value = Dist.CLIENT)
public final class DataGenerators {
    private DataGenerators() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        PackOutput output = event.getGenerator().getPackOutput();
        var registries = event.getLookupProvider();
        event.addProvider(new AdvancementProvider(output, registries, List.of(new Advancements())));
        event.createProvider(BlockTags::new);
        event.createProvider(ItemTags::new);
        event.createProvider(CraftingRecipes.Runner::new);
        event.addProvider(new LootTableProvider(output, Collections.emptySet(),
            List.of(new LootTableProvider.SubProviderEntry(BlockLoot::new, LootContextParamSets.BLOCK)), registries));
        event.createProvider(BlockStates::new);
        event.createProvider(Languages.English::new);
    }
}
