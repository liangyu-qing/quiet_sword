package net.mcreator.yu.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mcreator.yu.YuMod;
import net.mcreator.yu.init.yumoditem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = YuMod.MODID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class YuSwordClient {

    private static Entity targetEntity;

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {

        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) {
            targetEntity = null;
            return;
        }

        Player player = mc.player;

        ItemStack stack = player.getMainHandItem();

        boolean active =
                player.isCrouching()
                        && stack.is(yumoditem.YU_SWORD.get());

        if (!active) {
            targetEntity = null;
            return;
        }

        double reach =
                player.getAttributeValue(
                        ForgeMod.ENTITY_REACH.get()
                );

        targetEntity = pickEntity(player, reach);
    }

    private static Entity pickEntity(Player player, double reach) {

        Minecraft mc = Minecraft.getInstance();

        Vec3 eye = player.getEyePosition();

        Vec3 look = player.getLookAngle();

        Vec3 end = eye.add(look.scale(reach));

        AABB box = player.getBoundingBox()
                .expandTowards(look.scale(reach))
                .inflate(1.0D);

        EntityHitResult result =
                ProjectileUtil.getEntityHitResult(
                        mc.level,
                        player,
                        eye,
                        end,
                        box,
                        e ->
                                e.isAlive()
                                        && e.isPickable()
                                        && e != player
                );

        return result == null ? null : result.getEntity();
    }

    @SubscribeEvent
    public static void renderOutline(RenderLevelStageEvent event) {

        if (event.getStage()
                != RenderLevelStageEvent.Stage.AFTER_ENTITIES)
            return;

        if (targetEntity == null) return;

        Minecraft mc = Minecraft.getInstance();

        PoseStack poseStack = event.getPoseStack();

        Vec3 cam = event.getCamera().getPosition();

        AABB box = targetEntity.getBoundingBox()
                .inflate(0.05D)
                .move(
                        -cam.x,
                        -cam.y,
                        -cam.z
                );

        MultiBufferSource.BufferSource buffer =
                mc.renderBuffers().bufferSource();

        LevelRenderer.renderLineBox(
                poseStack,
                buffer.getBuffer(RenderType.lines()),
                box,
                1F,
                0F,
                0F,
                1F
        );

        buffer.endBatch(RenderType.lines());
    }
}