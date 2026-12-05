package net.permutated.exmachinis.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.permutated.exmachinis.ModRegistry;
import net.permutated.exmachinis.components.DirectionComponent;

import org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;
import java.util.Optional;

import static net.permutated.exmachinis.util.TranslationKey.translateTooltip;

public class ComparatorUpgradeItem extends Item {
    public ComparatorUpgradeItem(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltip, tooltipFlag);
        String direction = Optional.of(stack)
            .map(s -> s.get(ModRegistry.DIRECTION_COMPONENT))
            .map(DirectionComponent::direction)
            .map(Direction::toString)
            .orElse("NONE");

        tooltip.accept(translateTooltip("comparatorDirection", direction).withStyle(ChatFormatting.WHITE));
        tooltip.accept(Component.empty());
        tooltip.accept(translateTooltip("comparatorSetDirection1").withStyle(ChatFormatting.GRAY));
        tooltip.accept(translateTooltip("comparatorSetDirection2").withStyle(ChatFormatting.GRAY));
        tooltip.accept(translateTooltip("comparatorSetDirection3").withStyle(ChatFormatting.GRAY));
    }

    public static @Nullable Direction getDirection(ItemStack stack) {
        if (stack.getItem() instanceof ComparatorUpgradeItem) {
            return Optional.of(stack)
                .map(s -> s.get(ModRegistry.DIRECTION_COMPONENT))
                .map(DirectionComponent::direction)
                .orElse(null);
        }
        return null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.isSecondaryUseActive()) {
            ItemStack stack = context.getItemInHand().copy();
            stack.set(ModRegistry.DIRECTION_COMPONENT, new DirectionComponent(context.getClickedFace()));
            if (context.getPlayer() != null) {
                context.getPlayer().setItemInHand(context.getHand(), stack);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            ItemStack stack = player.getItemInHand(hand).copy();
            stack.remove(ModRegistry.DIRECTION_COMPONENT);
            return InteractionResult.CONSUME.heldItemTransformedTo(stack);
        }
        return super.use(level, player, hand);
    }
}
