package net.permutated.exmachinis.data.client;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.permutated.exmachinis.ExMachinis;
import net.permutated.exmachinis.ModRegistry;
import net.permutated.exmachinis.machines.hammer.FluxHammerBlock;
import net.permutated.exmachinis.util.Constants;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;
import static net.permutated.exmachinis.util.ResourceUtil.block;

public class BlockStates extends ModelProvider {
    public BlockStates(PackOutput output) {
        super(output, ExMachinis.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        var hammer = ModRegistry.FLUX_HAMMER_BLOCK.get();
        var normal = block(Constants.FLUX_HAMMER);
        var hopper = block(Constants.FLUX_HAMMER + "_hopper");
        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(hammer)
            .with(PropertyDispatch.initial(FluxHammerBlock.HOPPER).select(false, plainVariant(normal)).select(true, plainVariant(hopper)))
            .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blocks.registerSimpleItemModel(hammer, hopper);

        var sieve = ModRegistry.FLUX_SIEVE_BLOCK.get();
        var model = block(Constants.FLUX_SIEVE);
        blocks.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(sieve, plainVariant(model)));
        blocks.registerSimpleItemModel(sieve, model);
        blocks.createTrivialCube(ModRegistry.FLUX_COMPACTOR_BLOCK.get());
        blocks.createTrivialCube(ModRegistry.ITEM_BUFFER_BLOCK.get());

        for (var item : ModRegistry.ITEMS.getEntries()) {
            if (!(item.get() instanceof BlockItem)) {
                items.generateFlatItem(item.get(), ModelTemplates.FLAT_ITEM);
            }
        }
    }
}
