package net.permutated.exmachinis.recipes;

import com.google.common.base.Preconditions;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.permutated.exmachinis.ModRegistry;
import net.permutated.exmachinis.util.Constants;
import net.permutated.exmachinis.util.IngredientStack;

public class CompactingRecipe implements Recipe<SingleRecipeInput> {
    public static final MapCodec<CompactingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        IngredientStack.CODEC.fieldOf(Constants.JSON.INPUT).forGetter(CompactingRecipe::getIngredient),
        ItemStackTemplate.CODEC.fieldOf(Constants.JSON.OUTPUT).forGetter(CompactingRecipe::getOutputTemplate)
    ).apply(instance, CompactingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CompactingRecipe> STREAM_CODEC = StreamCodec.composite(
        IngredientStack.STREAM_CODEC, CompactingRecipe::getIngredient,
        ItemStackTemplate.STREAM_CODEC, CompactingRecipe::getOutputTemplate,
        CompactingRecipe::new
    );

    private final IngredientStack ingredient;
    private final ItemStackTemplate output;

    public CompactingRecipe(IngredientStack input, ItemStackTemplate output) {
        Preconditions.checkNotNull(input, "input cannot be null.");
        Preconditions.checkState(input.count() > 0, "input count must be greater than 0");
        Preconditions.checkNotNull(output, "output cannot be null.");

        this.ingredient = input;
        this.output = output;
    }

    @Override
    public RecipeSerializer<CompactingRecipe> getSerializer() {
        return ModRegistry.COMPACTING_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<CompactingRecipe> getType() {
        return ModRegistry.COMPACTING_RECIPE_TYPE.get();
    }

    public IngredientStack getIngredient() {
        return ingredient;
    }

    public ItemStackTemplate getOutputTemplate() {
        return output;
    }

    public ItemStack getOutput() {
        return output.create();
    }

    @Override
    public boolean matches(SingleRecipeInput recipeInput, Level level) {
        return this.ingredient.test(recipeInput.getItem(0));
    }

    @Override
    public ItemStack assemble(SingleRecipeInput recipeInput) {
        return getOutput();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
