package com.github.Stick404.fireworeks.client;

import com.github.Stick404.fireworeks.FireWorekEntity;
import com.github.Stick404.fireworeks.Fireworeks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FireworkRocketRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Environment(value= EnvType.CLIENT)
public class FireWorekRenderer extends EntityRenderer<FireWorekEntity,FireWorekRenderingState> {
    private final ItemModelResolver itemModelResolver;
    private final static ItemStack stack = new ItemStack(Fireworeks.REGISTERED_ITEM);

    protected FireWorekRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public void submit(FireWorekRenderingState entityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        poseStack.mulPose(cameraRenderState.orientation);

        entityRenderState.item.submit(poseStack, submitNodeCollector, entityRenderState.lightCoords, OverlayTexture.NO_OVERLAY, entityRenderState.outlineColor);

        poseStack.popPose();
        super.submit(entityRenderState, poseStack, submitNodeCollector, cameraRenderState);
    }

    @Override
    public void extractRenderState(FireWorekEntity entity, FireWorekRenderingState entityRenderState, float f) {
        super.extractRenderState(entity, entityRenderState, f);
        this.itemModelResolver.updateForNonLiving(entityRenderState.item, stack, ItemDisplayContext.GROUND, entity);
    }

    @Override
    public FireWorekRenderingState createRenderState() {
        return new FireWorekRenderingState();
    }
}
