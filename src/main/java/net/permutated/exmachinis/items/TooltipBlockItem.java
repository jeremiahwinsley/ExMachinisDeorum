package net.permutated.exmachinis.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;

import static net.permutated.exmachinis.util.TranslationKey.translateTooltip;

/**
 * BlockItem with an optional extra tooltip line. Blocks no longer add item tooltips themselves.
 */
public class TooltipBlockItem extends BlockItem {
    @Nullable
    private final String tooltip;

    public TooltipBlockItem(Block block, Properties properties, @Nullable String tooltip) {
        super(block, properties);
        this.tooltip = tooltip;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, builder, tooltipFlag);
        if (tooltip != null) {
            builder.accept(translateTooltip(tooltip));
        }
    }
}
