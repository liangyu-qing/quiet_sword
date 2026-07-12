package net.mcreator.yu.client.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.yu.client.model.BackItemModel;
import net.mcreator.yu.item.Yu1Item;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BackItemLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final BackItemModel model;

    public BackItemLayer(PlayerRenderer renderer, BackItemModel model) {
        super(renderer);
        this.model = model;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack mainHand = player.getMainHandItem();
        if (!(mainHand.getItem() instanceof Yu1Item)) return;

        poseStack.pushPose();

        // 平移到背部合适位置（根据玩家高度调整 y 偏移）
        poseStack.translate(0.0D, -1.0D, 1.2D);


        float speed = 16.0f;
        float angle = (ageInTicks * speed) % 360;
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));

        // 1. 渲染背部图片（固定全亮，避免黑暗影响）
        model.renderToBuffer(poseStack,
                bufferSource.getBuffer(model.renderType(BackItemModel.TEXTURE)),
                0xF000F0,                      // 全亮
                OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);




        poseStack.popPose();
    }
}