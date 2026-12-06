package net.permutated.exmachinis.events;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.permutated.exmachinis.ExMachinis;
import net.permutated.exmachinis.ModRegistry;
import net.permutated.exmachinis.compat.exnihilo.ExNihiloAPI;
import net.permutated.exmachinis.machines.base.AbstractMachineBlock;
import net.permutated.exmachinis.recipes.CompactingRecipe;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = ExMachinis.MODID)
public class ServerEventHandler {

    private ServerEventHandler() {
        // nothing to do
    }

    public static void loadCompactingRecipes(RecipeMap recipeMap) {
        List<RecipeHolder<CompactingRecipe>> compactingRecipes = new ArrayList<>(recipeMap
            .byType(ModRegistry.COMPACTING_RECIPE_TYPE.get()));
        ModRegistry.COMPACTING_REGISTRY.setRecipeList(compactingRecipes);
        ExMachinis.LOGGER.debug("Registered {} compacting recipes", compactingRecipes.size());
    }

    @SubscribeEvent
    public static void onServerStartedEvent(final ServerStartedEvent event) {
        ExMachinis.LOGGER.debug("Loading recipes on server startup");
        loadCompactingRecipes(event.getServer().getRecipeManager().recipeMap());
    }

    @SubscribeEvent
    public static void onDatapackSync(final OnDatapackSyncEvent event) {
        // fires after /reload (and on join): refresh the server-side cache, and send the recipes to clients for JEI
        if (event.getPlayer() == null) {
            loadCompactingRecipes(event.getPlayerList().getServer().getRecipeManager().recipeMap());
        }
        event.sendRecipes(ModRegistry.COMPACTING_RECIPE_TYPE.get());
    }

    @SubscribeEvent
    public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel level
            && event.getEntity().isShiftKeyDown()
            && ExNihiloAPI.isHammerItem(event.getItemStack())
        ) {
            BlockState blockState = level.getBlockState(event.getPos());
            if (blockState.getBlock() instanceof AbstractMachineBlock) {
                Direction facing = event.getHitVec().getDirection();
                Direction output = blockState.getValue(AbstractMachineBlock.OUTPUT);
                event.setUseBlock(TriState.FALSE);
                if (!facing.equals(output)) {
                    level.setBlock(event.getPos(), blockState.setValue(AbstractMachineBlock.OUTPUT, facing), Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}
