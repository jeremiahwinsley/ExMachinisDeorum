package net.permutated.exmachinis.util;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Exposes one of the machine's legacy {@link IItemHandler} views through the NeoForge 26.1 transfer API
 * ({@link ResourceHandler}), which is what {@code Capabilities.Item.BLOCK} expects.
 * <p>
 * Changes are applied to the legacy handler straight away. To support transactions being aborted,
 * the contents of the backing {@link ItemStackHandler}s are snapshotted before the first change in a transaction
 * and restored if the transaction is rolled back.
 */
@SuppressWarnings("removal") // the legacy item handlers are deprecated for removal
public class ItemHandlerResourceAdapter extends SnapshotJournal<List<List<ItemStack>>> implements ResourceHandler<ItemResource> {
    private final IItemHandler handler;
    private final List<ItemStackHandler> backing;

    /**
     * @param handler the view that other blocks interact with
     * @param backing every handler that the view can change, for snapshots
     */
    public ItemHandlerResourceAdapter(IItemHandler handler, List<ItemStackHandler> backing) {
        this.handler = handler;
        this.backing = backing;
    }

    @Override
    public int size() {
        return handler.getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(handler.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return handler.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        int limit = handler.getSlotLimit(index);
        return resource.isEmpty() ? limit : Math.min(limit, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return !resource.isEmpty() && handler.isItemValid(index, resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || index < 0 || index >= handler.getSlots()) {
            return 0;
        }

        ItemStack stack = resource.toStack(amount);
        int inserted = amount - handler.insertItem(index, stack, true).getCount();
        if (inserted <= 0) {
            return 0;
        }

        updateSnapshots(transaction);
        return amount - handler.insertItem(index, resource.toStack(amount), false).getCount();
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || index < 0 || index >= handler.getSlots()) {
            return 0;
        }

        ItemStack current = handler.getStackInSlot(index);
        if (current.isEmpty() || !resource.matches(current)) {
            return 0;
        }

        if (handler.extractItem(index, amount, true).isEmpty()) {
            return 0;
        }

        updateSnapshots(transaction);
        return handler.extractItem(index, amount, false).getCount();
    }

    @Override
    protected List<List<ItemStack>> createSnapshot() {
        List<List<ItemStack>> snapshot = new ArrayList<>(backing.size());
        for (ItemStackHandler stackHandler : backing) {
            List<ItemStack> stacks = new ArrayList<>(stackHandler.getSlots());
            for (int i = 0; i < stackHandler.getSlots(); i++) {
                stacks.add(stackHandler.getStackInSlot(i).copy());
            }
            snapshot.add(stacks);
        }
        return snapshot;
    }

    @Override
    protected void revertToSnapshot(List<List<ItemStack>> snapshot) {
        for (int h = 0; h < backing.size(); h++) {
            ItemStackHandler stackHandler = backing.get(h);
            List<ItemStack> stacks = snapshot.get(h);
            for (int i = 0; i < stacks.size(); i++) {
                stackHandler.setStackInSlot(i, stacks.get(i).copy());
            }
        }
    }
}
