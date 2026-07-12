package net.mcreator.yu.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.mcreator.yu.YuMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BackItemModel extends EntityModel<Player> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(YuMod.MODID, "textures/entity/071.png");
    private final ModelPart main;

    public BackItemModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.main = root.getChild("main");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();
        // 创建一个平面：宽 16 高 16，厚度 0
        part.addOrReplaceChild("main",
                CubeListBuilder.create()
// 设置纹理偏移量，第一个参数是水平偏移，第二个参数是垂直偏移
                        .texOffs(0, 0)
// 添加一个盒子模型，参数分别为：x位置、y位置、z位置、宽度、高度、深度
// 这里创建了一个在x=-8, y=-8, z=0位置，宽度64，高度64，深度0的平面
                        .addBox(-32.0F, -32.0F, 0.0F, 64.0F, 64.0F, 0.0F),
// 设置部件的偏移位置，x=0, y=0, z=0，表示没有额外偏移
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        main.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }

    @Override
    public void setupAnim(Player entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // 如果需要摆动动画，可以在这里添加
    }
}