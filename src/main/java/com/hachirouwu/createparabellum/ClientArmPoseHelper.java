package com.hachirouwu.createparabellum;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ClientArmPoseHelper {

    public static boolean poseArm(LivingEntity entity, HumanoidModel<?> model, ModelPart arm, boolean isRightArm) {
        if (entity.isUsingItem()) return false;

        // Determine which hand this arm corresponds to
        InteractionHand hand;
        if (isRightArm) {
            hand = (entity.getMainArm() == HumanoidArm.RIGHT) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        } else {
            hand = (entity.getMainArm() == HumanoidArm.LEFT) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        }

        ItemStack stack = entity.getItemInHand(hand);
        if (stack.getItem() == ModItems.REVOLVER.get()) {
            // Always aim when holding revolver (no reload check)
            arm.xRot = model.head.xRot + 0.1f - (float)Math.PI / 2;
            if (model.crouching) arm.xRot -= 0.4f;
            arm.yRot = model.head.yRot + (isRightArm ? -0.3f : 0.3f);
            return true;
        }

        // Check other hand for two-handed aiming
        InteractionHand otherHand = (hand == InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack otherStack = entity.getItemInHand(otherHand);
        if (otherStack.getItem() == ModItems.REVOLVER.get() && stack.isEmpty()) {
            arm.xRot = model.head.xRot - 1.5f;
            if (model.crouching) arm.xRot -= 0.4f;
            arm.yRot = model.head.yRot + (isRightArm ? -0.6f : 0.6f);
            return true;
        }

        return false;
    }
}