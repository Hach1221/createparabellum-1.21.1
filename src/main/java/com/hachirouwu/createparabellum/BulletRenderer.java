package com.hachirouwu.createparabellum;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BulletRenderer extends EntityRenderer<BulletEntity> {
    private static final ResourceLocation COPPER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "textures/entity/bullet_copper.png");
    private static final ResourceLocation ZINC_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "textures/entity/bullet_zinc.png");
    private static final ResourceLocation SCRAP_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "textures/entity/bullet_scrap.png");
    private static final ResourceLocation HELLFIRE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "textures/entity/bullet_hellfire.png");
    private static final ResourceLocation TRANQUILIZER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "textures/entity/bullet_tranquilizer.png");
    private static final ResourceLocation SONIC_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(CreateParabellum.MODID, "textures/entity/bullet_sonic.png");

    public BulletRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(BulletEntity entity) {
        return switch (entity.getAmmoType()) {
            case COPPER -> COPPER_TEXTURE;
            case ZINC -> ZINC_TEXTURE;
            case SCRAP -> SCRAP_TEXTURE;
            case HELLFIRE -> HELLFIRE_TEXTURE;
            case TRANQUILIZER -> TRANQUILIZER_TEXTURE;
            case SONIC -> SONIC_TEXTURE;
        };
    }

    @Override
    public void render(BulletEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(0.2f, 0.2f, 0.2f);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
        vertex(vertexConsumer, pose, -0.5f, -0.5f, 0, 0, 1, packedLight);
        vertex(vertexConsumer, pose,  0.5f, -0.5f, 0, 1, 1, packedLight);
        vertex(vertexConsumer, pose,  0.5f,  0.5f, 0, 1, 0, packedLight);
        vertex(vertexConsumer, pose, -0.5f,  0.5f, 0, 0, 0, packedLight);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v, int packedLight) {
        consumer.addVertex(pose, x, y, z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, 0, 0, 1);
    }
}