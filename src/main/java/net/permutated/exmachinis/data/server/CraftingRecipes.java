package net.permutated.exmachinis.data.server;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.permutated.exmachinis.ExMachinis;
import net.permutated.exmachinis.ModRegistry;
import net.permutated.exmachinis.data.builders.CompactingRecipeBuilder;
import thedarkcolour.exdeorum.registry.EItems;

import java.util.Map;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CraftingRecipes extends RecipeProvider {
    public CraftingRecipes(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    private ShapedRecipeBuilder shaped(ItemLike provider) {
        return shaped(RecipeCategory.MISC, provider)
            .group(ExMachinis.MODID);
    }

    @Override
    protected void buildRecipes() {
        buildCraftingRecipes(output);
        buildCompactingRecipes(output);
    }

    protected void buildCraftingRecipes(RecipeOutput consumer) {
        shaped(ModRegistry.GOLD_UPGRADE.get())
            .pattern("tct")
            .pattern("gdg")
            .pattern("ggg")
            .define('t', Items.CYAN_TERRACOTTA)
            .define('c', Tags.Items.DYES_GREEN)
            .define('d', Tags.Items.INGOTS_GOLD)
            .define('g', Tags.Items.GLASS_BLOCKS)
            .unlockedBy("has_gold_ingot", has(Tags.Items.INGOTS_GOLD))
            .save(consumer);

        shaped(ModRegistry.DIAMOND_UPGRADE.get())
            .pattern("nun")
            .pattern("nun")
            .pattern("nun")
            .define('u', ModRegistry.GOLD_UPGRADE.get())
            .define('n', Tags.Items.GEMS_DIAMOND)
            .unlockedBy("has_diamond", has(Tags.Items.GEMS_DIAMOND))
            .save(consumer);

        shaped(ModRegistry.NETHERITE_UPGRADE.get())
            .pattern("nun")
            .pattern("nun")
            .pattern("nun")
            .define('u', ModRegistry.DIAMOND_UPGRADE.get())
            .define('n', Tags.Items.INGOTS_NETHERITE)
            .unlockedBy("has_netherite_ingot", has(Tags.Items.INGOTS_NETHERITE))
            .save(consumer);

        shaped(ModRegistry.COMPARATOR_UPGRADE.get())
            .pattern("tct")
            .pattern("gdg")
            .pattern("ggg")
            .define('t', Items.CYAN_TERRACOTTA)
            .define('c', Tags.Items.DYES_GREEN)
            .define('d', Items.COMPARATOR)
            .define('g', Tags.Items.GLASS_BLOCKS)
            .unlockedBy("has_comparator", has(Items.COMPARATOR))
            .save(consumer);

        shaped(ModRegistry.FLUX_SIEVE_ITEM.get())
            .pattern("bbb")
            .pattern("bsb")
            .pattern("ihi")
            .define('b', Items.IRON_BARS)
            .define('s', ModRegistry.SIEVES)
            .define('i', Tags.Items.STORAGE_BLOCKS_IRON)
            .define('h', Items.HOPPER)
            .unlockedBy("has_sieve", has(ModRegistry.SIEVES))
            .save(consumer);

        var hammerItem = EItems.DIAMOND_HAMMER.get();
        shaped(ModRegistry.FLUX_HAMMER_ITEM.get())
            .pattern("ggg")
            .pattern("gdg")
            .pattern("ihi")
            .define('g', Tags.Items.GLASS_PANES)
            .define('d', hammerItem)
            .define('i', Tags.Items.STORAGE_BLOCKS_IRON)
            .define('h', Items.HOPPER)
            .unlockedBy("has_diamond_hammer", has(hammerItem))
            .save(consumer);

        shaped(ModRegistry.FLUX_COMPACTOR_ITEM.get())
            .pattern("ipi")
            .pattern("pcp")
            .pattern("ihi")
            .define('i', Tags.Items.STORAGE_BLOCKS_IRON)
            .define('p', Items.PISTON)
            .define('c', Items.COMPARATOR)
            .define('h', Items.HOPPER)
            .unlockedBy("has_hopper", has(Items.HOPPER))
            .save(consumer);

        shaped(ModRegistry.ITEM_BUFFER_ITEM.get())
            .pattern("iri")
            .pattern("ici")
            .pattern("ihi")
            .define('i', Tags.Items.INGOTS_IRON)
            .define('r', Tags.Items.DUSTS_REDSTONE)
            .define('c', Tags.Items.CHESTS_WOODEN)
            .define('h', Items.HOPPER)
            .unlockedBy("has_hopper", has(Items.HOPPER))
            .save(consumer);
    }

    protected void buildCompactingRecipes(RecipeOutput consumer) {
        CompactingRecipeBuilder.save(consumer, EItems.IRON_ORE_CHUNK.get(), Items.IRON_ORE);

        CompactingRecipeBuilder.save(consumer, EItems.GOLD_ORE_CHUNK.get(), Items.GOLD_ORE);

        CompactingRecipeBuilder.save(consumer, EItems.COPPER_ORE_CHUNK.get(), Items.COPPER_ORE);

        for (String metal : List.of("lead", "nickel", "silver", "tin", "aluminum",
                "platinum", "uranium", "zinc", "iridium", "osmium")) {
            var ore = BuiltInRegistries.ITEM.get(Identifier.fromNamespaceAndPath("alltheores", metal + "_ore")).orElseThrow();
            var chunk = BuiltInRegistries.ITEM.get(Identifier.fromNamespaceAndPath("exdeorum", metal + "_ore_chunk")).orElseThrow();
            CompactingRecipeBuilder.save(consumer, chunk.value(), ore.value());
        }

        var pebbleMap = Map.ofEntries(
            Map.entry(Blocks.ANDESITE, EItems.ANDESITE_PEBBLE.get()),
            Map.entry(Blocks.BASALT, EItems.BASALT_PEBBLE.get()),
            Map.entry(Blocks.BLACKSTONE, EItems.BLACKSTONE_PEBBLE.get()),
            Map.entry(Blocks.STONE, EItems.STONE_PEBBLE.get()),
            Map.entry(Blocks.CALCITE, EItems.CALCITE_PEBBLE.get()),
            Map.entry(Blocks.DEEPSLATE, EItems.DEEPSLATE_PEBBLE.get()),
            Map.entry(Blocks.DIORITE, EItems.DIORITE_PEBBLE.get()),
            Map.entry(Blocks.GRANITE, EItems.GRANITE_PEBBLE.get()),
            Map.entry(Blocks.TUFF, EItems.TUFF_PEBBLE.get())
        );

        pebbleMap.forEach((block, pebble) -> CompactingRecipeBuilder.save(consumer, pebble, block.asItem()));
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new CraftingRecipes(registries, output);
        }

        @Override
        public String getName() {
            return "Ex Machinis recipes";
        }
    }
}
