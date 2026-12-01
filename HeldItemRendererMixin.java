package com.example.visiblehands.mixin;

import com.example.visiblehands.VisibleHandsConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla chỉ vẽ cánh tay ở góc nhìn thứ nhất khi tay TRỐNG (hoặc cầm bản đồ).
 * Mixin này vẽ thêm cánh tay (dùng đúng skin + tay áo của người chơi) ngay trước khi
 * item được vẽ, nên item sẽ nằm "trong tay" người chơi.
 */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    /** Hàm private của vanilla dùng để vẽ cánh tay ở tư thế tay trống. */
    @Shadow
    protected abstract void renderArmHoldingItem(MatrixStack matrices,
                                                 VertexConsumerProvider vertexConsumers,
                                                 int light,
                                                 float equipProgress,
                                                 float swingProgress,
                                                 Arm arm);

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void visiblehands$renderArm(AbstractClientPlayerEntity player,
                                        float tickDelta,
                                        float pitch,
                                        Hand hand,
                                        float swingProgress,
                                        ItemStack item,
                                        float equipProgress,
                                        MatrixStack matrices,
                                        VertexConsumerProvider vertexConsumers,
                                        int light,
                                        CallbackInfo ci) {
        VisibleHandsConfig cfg = VisibleHandsConfig.get();

        // Tay trống: vanilla tự vẽ rồi.
        if (!cfg.enabled || item.isEmpty() || player.isInvisible()) {
            return;
        }
        // Bản đồ và nỏ có cách đặt tay riêng, bỏ qua để không bị vẽ đè/lệch.
        if (item.getItem() instanceof FilledMapItem || item.getItem() instanceof CrossbowItem) {
            return;
        }
        if (hand == Hand.OFF_HAND && !cfg.renderOffhand) {
            return;
        }
        if (!cfg.renderWhileUsing && player.isUsingItem() && player.getActiveHand() == hand) {
            return;
        }

        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1.0F : -1.0F;

        matrices.push();
        matrices.translate(side * cfg.offsetX, cfg.offsetY, cfg.offsetZ);
        this.renderArmHoldingItem(matrices, vertexConsumers, light, equipProgress, swingProgress, arm);
        matrices.pop();
    }
}
