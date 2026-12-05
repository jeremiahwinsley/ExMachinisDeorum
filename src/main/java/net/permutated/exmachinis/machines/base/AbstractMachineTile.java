package net.permutated.exmachinis.machines.base;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.permutated.exmachinis.ConfigHolder;
import net.permutated.exmachinis.ExMachinis;
import net.permutated.exmachinis.compat.exnihilo.ExNihiloAPI;
import net.permutated.exmachinis.items.ComparatorUpgradeItem;
import net.permutated.exmachinis.items.UpgradeItem;
import net.permutated.exmachinis.util.Constants;
import net.permutated.exmachinis.util.ItemHandlerResourceAdapter;
import net.permutated.exmachinis.util.OverlayItemHandler;
import net.permutated.exmachinis.util.PipeItemHandler;
import net.permutated.exmachinis.util.WorkStatus;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class AbstractMachineTile extends BlockEntity {
    protected int version = 1;
    protected AbstractMachineTile(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState state) {
        super(blockEntityType, pos, state);
    }

    protected WorkStatus workStatus = WorkStatus.NONE;

    protected final MachineEnergyStorage energyStorage = new MachineEnergyStorage(getMaxEnergyStorage(), getMaxEnergyTransfer());

    protected final ItemStackHandler itemStackHandler = new MachineItemStackHandler(enableComparatorSlot() ? 18 : 9) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return AbstractMachineTile.this.isItemValid(stack);
        }
    };

    protected final ItemStackHandler upgradeStackHandler = new MachineItemStackHandler((enableMeshSlot() || enableComparatorSlot()) ? 2 : 1) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == 0) {
                return stack.getItem() instanceof UpgradeItem;
            } else {
                return (enableMeshSlot() && ExNihiloAPI.isMeshItem(stack))
                    || (enableComparatorSlot() && stack.getItem() instanceof ComparatorUpgradeItem);
            }
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 ? 3 : 1;
        }
    };

    protected int getMaxEnergyStorage() {
        return ConfigHolder.SERVER.energyBufferSize.get();
    }

    protected int getMaxEnergyTransfer() {
        return ConfigHolder.SERVER.maxEnergyPerTick.get();
    }

    protected int getUpgradeItemsProcessed() {
        var upgradeStack = upgradeStackHandler.getStackInSlot(0);
        if (upgradeStack.getItem() instanceof UpgradeItem upgradeItem && upgradeStack.getCount() > 0) {
            int upgradeCount = Mth.clamp(upgradeStack.getCount(), 1, 3);
            return upgradeItem.getTier().getItemsProcessed(upgradeCount);
        }
        return 1;
    }

    protected int getUpgradeTickDelay() {
        var upgradeStack = upgradeStackHandler.getStackInSlot(0);
        if (upgradeStack.getItem() instanceof UpgradeItem upgradeItem) {
            return switch (upgradeItem.getTier()) {
                case GOLD -> ConfigHolder.SERVER.goldTicksPerOperation.get();
                case DIAMOND -> ConfigHolder.SERVER.diamondTicksPerOperation.get();
                case NETHERITE -> ConfigHolder.SERVER.netheriteTicksPerOperation.get();
            };
        }
        return ConfigHolder.SERVER.goldTicksPerOperation.get();
    }

    protected int getUpgradeEnergyCost() {
        var upgradeStack = upgradeStackHandler.getStackInSlot(0);
        if (upgradeStack.getItem() instanceof UpgradeItem upgradeItem) {
            return switch (upgradeItem.getTier()) {
                case GOLD -> ConfigHolder.SERVER.goldEnergyPerBlock.get();
                case DIAMOND -> ConfigHolder.SERVER.diamondEnergyPerBlock.get();
                case NETHERITE -> ConfigHolder.SERVER.netheriteEnergyPerBlock.get();
            };
        }
        return ConfigHolder.SERVER.goldEnergyPerBlock.get();
    }

    protected abstract boolean isItemValid(ItemStack stack);

    protected boolean enableMeshSlot() {
        return false;
    }
    protected boolean enableComparatorSlot() {
        return false;
    }

    protected final IItemHandler pipeItemHandler = new PipeItemHandler(itemStackHandler);
    protected final IItemHandler overlayItemhandler = new OverlayItemHandler(itemStackHandler, upgradeStackHandler);

    // NeoForge 26.1 transfer API views of the legacy handlers above, for capabilities
    protected final ItemHandlerResourceAdapter pipeResourceHandler = new ItemHandlerResourceAdapter(pipeItemHandler, List.of(itemStackHandler));
    protected final ItemHandlerResourceAdapter overlayResourceHandler = new ItemHandlerResourceAdapter(overlayItemhandler, List.of(upgradeStackHandler, itemStackHandler));

    /**
     * Helper method for registering capabilities. Called by ForgeEventHandler.
     * @param event the registration event
     * @param blockEntityType the block entity being registered
     */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<? extends AbstractMachineTile> blockEntityType) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, blockEntityType, (machine, side) -> side == null ? machine.overlayResourceHandler : machine.pipeResourceHandler);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, blockEntityType, (machine, side) -> machine.energyStorage);
    }

    /**
     * Get the item handler of the inventory next to this machine, if any.
     *
     * @param pos the position of the inventory
     * @param side the side of the inventory being accessed
     * @return a legacy view of the inventory, or null if there is none
     */
    @Nullable
    protected IItemHandler getNeighbourItemHandler(BlockPos pos, @Nullable net.minecraft.core.Direction side) {
        if (level == null) {
            return null;
        }
        var handler = level.getCapability(Capabilities.Item.BLOCK, pos, side);
        return handler == null ? null : IItemHandler.of(handler);
    }

    public void dropItems() {
        AbstractMachineTile.dropItems(level, worldPosition, itemStackHandler);
        AbstractMachineTile.dropItems(level, worldPosition, upgradeStackHandler);
    }

    /**
     * Since 1.21.5, block removal hooks run after the block entity is gone, so drop the contents here instead.
     */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        dropItems();
    }

    int remainder = 0;
    private long lastTicked = 0L;

    public boolean canTick(final int every) {
        long gameTime = level != null ? level.getGameTime() : 0L;
        if (gameTime != lastTicked) {
            lastTicked = gameTime;
            remainder = (int) (offset(gameTime) % every);
            return remainder == 0;
        }
        return false;
    }

    int offset = 0;

    /**
     * Add a random offset between 0 and 19 ticks.
     * This is generated once per block entity on the first tick.
     *
     * @param gameTime the current game time
     * @return the tick delay with the saved offset
     */
    protected long offset(final long gameTime) {
        if (offset == 0) offset += ThreadLocalRandom.current().nextInt(0, 20);
        return gameTime + offset;
    }

    public abstract void tick();

    @SuppressWarnings("java:S1172") // unused arguments are required
    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState state, T blockEntity) {
        if (blockEntity instanceof AbstractMachineTile machineTile) {
            machineTile.tick();
        }
    }

    public int getMaxWork() {
        return getUpgradeTickDelay();
    }

    public int getWork() {
        return remainder;
    }

    public WorkStatus getWorkStatus() {
        return this.workStatus;
    }

    protected static void dropItems(@Nullable Level world, BlockPos pos, IItemHandler itemHandler) {
        for (int i = 0; i < itemHandler.getSlots(); ++i) {
            ItemStack itemstack = itemHandler.getStackInSlot(i);

            if (itemstack.getCount() > 0 && world != null) {
                Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), itemstack);
            }
        }
    }

    /**
     * Serialize data to be sent to the GUI on the client.
     * <p>
     * Overrides MUST call the super method first to ensure correct deserialization.
     *
     * @param packetBuffer the packet ready to be filled
     */
    public void updateContainer(FriendlyByteBuf packetBuffer) {
        packetBuffer.writeBoolean(enableMeshSlot());
        packetBuffer.writeBoolean(enableComparatorSlot());
        packetBuffer.writeBlockPos(worldPosition);
    }

    // Save TE data to disk
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt(Constants.NBT.VERSION, version);
        output.putInt(Constants.NBT.ENERGY, energyStorage.getEnergyStored());
        itemStackHandler.serialize(output.child(Constants.NBT.INVENTORY));
        upgradeStackHandler.serialize(output.child(Constants.NBT.UPGRADES));
    }


    // Load TE data from disk
    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        version = input.getIntOr(Constants.NBT.VERSION, 1);
        energyStorage.setEnergy(input.getIntOr(Constants.NBT.ENERGY, 0));
        itemStackHandler.deserialize(input.childOrEmpty(Constants.NBT.INVENTORY));
        upgradeStackHandler.deserialize(input.childOrEmpty(Constants.NBT.UPGRADES));
    }

    // Called whenever a block update happens on the client
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @SuppressWarnings("java:S3776") // complexity warning
    protected void sortSlots() {
        // iterate over each slot
        for (int i = 0; i < itemStackHandler.getSlots(); i++) {
            ItemStack stack = itemStackHandler.getStackInSlot(i);
            // see if this stack is full
            int missing = stack.getMaxStackSize() - stack.getCount();
            if (!stack.isEmpty() && missing > 0) {
                // if it's not full, iterate over the slots after this one and look for matching stacks
                for (int j = i + 1; j < itemStackHandler.getSlots() && missing > 0; j++) {
                    ItemStack match = itemStackHandler.getStackInSlot(j);
                    if (stack.is(match.getItem())) {
                        // found a matching stack, let's test if we can combine it with the first one
                        var simulate = itemStackHandler.extractItem(j, missing, true);
                        if (!simulate.isEmpty() && itemStackHandler.insertItem(i, simulate, true).isEmpty()) {
                            // we can, so actually combine the stacks
                            var actual = itemStackHandler.extractItem(j, simulate.getCount(), false);
                            var result = itemStackHandler.insertItem(i, actual, false);
                            missing -= actual.getCount();

                            // should not happen but just in case
                            if (!result.isEmpty()) {
                                ExMachinis.LOGGER.error("non-empty itemstack returned from sorting: {}", result);
                            }
                        }
                    }
                }
            }
        }
    }

    public class MachineItemStackHandler extends ItemStackHandler {
        Runnable listener = null;
        public MachineItemStackHandler(int size) {
            super(size);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (listener != null) listener.run();
            setChanged();
        }
        public void setListener(Runnable listener) {
            this.listener = listener;
        }
    }

    public class MachineEnergyStorage extends SimpleEnergyHandler {

        public MachineEnergyStorage(int capacity, int maxReceive) {
            super(capacity, maxReceive, 0);
        }

        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }

        public int getEnergyStored() {
            return this.energy;
        }

        public int getMaxEnergyStored() {
            return this.capacity;
        }

        /**
         * Load a saved energy amount, clamped to the capacity.
         */
        public void setEnergy(int amount) {
            this.energy = Mth.clamp(amount, 0, this.capacity);
        }

        public boolean consumeEnergy(int request, boolean simulate) {
            int consumed = Math.max(0, request);
            if (this.energy > consumed) {
                if (!simulate) {
                    set(this.energy - consumed);
                }
                return true;
            }
            return false;
        }
    }
}
