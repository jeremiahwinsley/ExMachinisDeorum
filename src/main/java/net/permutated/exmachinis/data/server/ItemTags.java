package net.permutated.exmachinis.data.server;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.minecraft.world.level.ItemLike;
import net.permutated.exmachinis.ExMachinis;
import net.permutated.exmachinis.ModRegistry;
import thedarkcolour.exdeorum.compat.CompatUtil;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ItemTags extends ItemTagsProvider {
    public ItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, ExMachinis.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        List<ItemLike> sieves = CompatUtil.getAvailableSieves(true, false);

        var sieveTag = tag(ModRegistry.SIEVES);
        for (ItemLike sieve : sieves) {
            sieveTag.add(sieve.asItem());
        }
    }
}
