package net.permutated.exmachinis.data.builders;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.RegisteredCondition;
import net.permutated.exmachinis.recipes.CompactingRecipe;
import net.permutated.exmachinis.util.IngredientStack;
import net.permutated.exmachinis.util.ResourceUtil;

public final class CompactingRecipeBuilder {
    private CompactingRecipeBuilder() {}

    public static void save(RecipeOutput output, Item input, Item result) {
        var resultKey = result.builtInRegistryHolder().key();
        var id = ResourceKey.create(Registries.RECIPE, ResourceUtil.prefix("compacting/" + resultKey.identifier().getPath()));
        var recipe = new CompactingRecipe(new IngredientStack(Ingredient.of(input), 4), new ItemStackTemplate(result));
        var inputExists = new RegisteredCondition<>(input.builtInRegistryHolder().key());
        if (resultKey.identifier().getNamespace().equals("alltheores")) {
            output.accept(id, recipe, null, new ModLoadedCondition("alltheores"), inputExists, new RegisteredCondition<>(resultKey));
        } else {
            output.accept(id, recipe, null, inputExists);
        }
    }
}
