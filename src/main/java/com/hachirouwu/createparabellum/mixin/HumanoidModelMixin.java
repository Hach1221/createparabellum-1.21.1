package com.hachirouwu.createparabellum.mixin;

import com.hachirouwu.createparabellum.ClientArmPoseHelper;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Unique
    private LivingEntity createparabellum$entity;
    @Unique
    private HumanoidModel.ArmPose createparabellum$leftArmPose;
    @Unique
    private HumanoidModel.ArmPose createparabellum$rightArmPose;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void setupAnimHead(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        this.createparabellum$entity = entity;
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        createparabellum$leftArmPose = model.leftArmPose;
        createparabellum$rightArmPose = model.rightArmPose;
    }

    @Inject(method = "poseRightArm", at = @At("HEAD"), cancellable = true)
    private void poseRightArm(CallbackInfo ci) {
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        if (createparabellum$entity != null && ClientArmPoseHelper.poseArm(createparabellum$entity, model, model.rightArm, true)) {
            model.rightArmPose = HumanoidModel.ArmPose.SPYGLASS; // prevent vanilla animation
            ci.cancel();
        }
    }

    @Inject(method = "poseLeftArm", at = @At("HEAD"), cancellable = true)
    private void poseLeftArm(CallbackInfo ci) {
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        if (createparabellum$entity != null && ClientArmPoseHelper.poseArm(createparabellum$entity, model, model.leftArm, false)) {
            model.leftArmPose = HumanoidModel.ArmPose.SPYGLASS;
            ci.cancel();
        }
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void setupAnimTail(CallbackInfo ci) {
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        model.rightArmPose = createparabellum$rightArmPose;
        model.leftArmPose = createparabellum$leftArmPose;
    }
}