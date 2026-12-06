package net.permutated.exmachinis.events;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.permutated.exmachinis.machines.buffer.ItemBufferScreen;
import net.permutated.exmachinis.machines.compactor.FluxCompactorScreen;
import net.permutated.exmachinis.machines.hammer.FluxHammerScreen;
import net.permutated.exmachinis.machines.sieve.FluxSieveScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.permutated.exmachinis.ExMachinis;
import net.permutated.exmachinis.ModRegistry;
import net.permutated.exmachinis.compat.exnihilo.ExNihiloAPI;
import net.permutated.exmachinis.machines.base.AbstractMachineBlock;
import net.permutated.exmachinis.util.Constants;

@EventBusSubscriber(modid = ExMachinis.MODID, value = Dist.CLIENT)
public class ClientEventHandler {

    private ClientEventHandler() {
        // nothing to do
    }

    @SubscribeEvent
    public static void registerMenuScreens(final RegisterMenuScreensEvent event) {
        event.register(ModRegistry.FLUX_SIEVE_MENU.get(), FluxSieveScreen::new);
        event.register(ModRegistry.FLUX_HAMMER_MENU.get(), FluxHammerScreen::new);
        event.register(ModRegistry.FLUX_COMPACTOR_MENU.get(), FluxCompactorScreen::new);
        event.register(ModRegistry.ITEM_BUFFER_MENU.get(), ItemBufferScreen::new);
    }

    @SubscribeEvent
    public static void onClientLoggedOutEvent(final ClientPlayerNetworkEvent.LoggingOut event) {
        ExMachinis.LOGGER.debug("Clearing recipe cache after logging out");
        ModRegistry.COMPACTING_REGISTRY.clearRecipes();
    }

    @SubscribeEvent
    public static void onRecipesReceived(final RecipesReceivedEvent event) {
        // in single player the integrated server already filled the shared cache
        if (ServerLifecycleHooks.getCurrentServer() == null) {
            ExMachinis.LOGGER.debug("Loading recipes on server sync");
            ServerEventHandler.loadCompactingRecipes(event.getRecipeMap());
        }
    }

    /**
     * While holding a hammer, outline the output face of the machine being looked at.
     */
    @SubscribeEvent
    public static void onExtractBlockOutline(final ExtractBlockOutlineRenderStateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        ItemStack inHand = player.getMainHandItem();
        if (inHand.isEmpty() || !ExNihiloAPI.isHammerItem(inHand)) {
            return;
        }

        BlockState state = event.getBlockState();
        if (!(state.getBlock() instanceof AbstractMachineBlock)) {
            return;
        }

        final BlockPos pos = event.getBlockPos();
        final Direction output = state.getValue(AbstractMachineBlock.OUTPUT);
        event.addCustomRenderer((renderState, buffer, poseStack, translucentPass, levelRenderState) -> {
            if (translucentPass != renderState.isTranslucent()) {
                return false;
            }

            Vec3 camera = levelRenderState.cameraRenderState.pos;
            VertexConsumer consumer = buffer.getBuffer(RenderTypes.lines());
            poseStack.pushPose();

            poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
            poseStack.translate(.5, .5, .5);
            poseStack.mulPose(Constants.ROTATIONS.get(output));
            poseStack.translate(-.5, -.5, -.5);

            // just outside the face, so the lines are not hidden by the block
            float x = -0.002f;
            drawLine(consumer, poseStack, x, 0.25f, 0.25f, x, 0.25f, 0.75f); // z0 to z1
            drawLine(consumer, poseStack, x, 0.75f, 0.25f, x, 0.75f, 0.75f); // z0 to z1 at y1
            drawLine(consumer, poseStack, x, 0.25f, 0.25f, x, 0.75f, 0.25f); // y0 to y1
            drawLine(consumer, poseStack, x, 0.25f, 0.75f, x, 0.75f, 0.75f); // y0 to y1 at z1

            poseStack.popPose();
            buffer.endLastBatch();
            return false; // keep the normal block outline
        });
    }

    public static final int BLUE = ARGB.color(255, 30, 136, 229);
    private static final float LINE_WIDTH = 3.0f;

    static void drawLine(VertexConsumer consumer, PoseStack stack, float x1, float y1, float z1, float x2, float y2, float z2) {
        float nX = x2 - x1;
        float nY = y2 - y1;
        float nZ = z2 - z1;
        float nLen = Mth.sqrt(nX * nX + nY * nY + nZ * nZ);

        nX = nX / nLen;
        nY = nY / nLen;
        nZ = nZ / nLen;

        PoseStack.Pose pose = stack.last();
        consumer.addVertex(pose, x1, y1, z1)
            .setColor(BLUE)
            .setNormal(pose, nX, nY, nZ)
            .setLineWidth(LINE_WIDTH);
        consumer.addVertex(pose, x2, y2, z2)
            .setColor(BLUE)
            .setNormal(pose, nX, nY, nZ)
            .setLineWidth(LINE_WIDTH);
    }
}
