package net.mcreator.yu.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.mcreator.yu.YuMod; // 👈 改这里
import net.mcreator.yu.init.yumoditem; // 👈 改这里

import java.util.List;

@Mod.EventBusSubscriber(modid = YuMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class TooltipRenderHandler {

    private static final ResourceLocation CUSTOM_BG = new ResourceLocation(YuMod.MODID, "textures/001.png");
    private static final int TEXTURE_WIDTH = 256;   // 图片实际宽度
    private static final int TEXTURE_HEIGHT = 128;  // 图片实际高度
    private static final int PADDING = 4;

    // ✅ 使用 Color 事件让原版背景透明
    @SubscribeEvent
    public static void onTooltipColor(RenderTooltipEvent.Color event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(yumoditem.YU_SWORD.get())) return;

        int transparent = 0x00000000; // 全透明
        event.setBackgroundStart(transparent);
        event.setBackgroundEnd(transparent);
        event.setBorderStart(transparent);
        event.setBorderEnd(transparent);
    }

    // ✅ 在 Pre 事件里只绘制自定义背景,不碰全局 Shader 颜色
    @SubscribeEvent
    public static void onRenderTooltipPre(RenderTooltipEvent.Pre event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(yumoditem.YU_SWORD.get())) return;

        GuiGraphics gui = event.getGraphics();
        Font font = event.getFont();
        List<ClientTooltipComponent> components = event.getComponents();
        int x = event.getX();
        int y = event.getY() - 20;

        // 计算宽高（方法名修正）
        int width = 256;   // 固定宽度
        int height = 128;  // 固定高度

        // 渲染自定义背景（使用默认不透明）
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F); // 完全正常绘制
        gui.blit(CUSTOM_BG, x, y, 0, 0, width, height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        RenderSystem.disableBlend();

        // 注意：不要取消原版渲染，因为文字还需要原版来画
        // 背景已经被 Color 事件设为透明，所以不会有重叠背景的问题
    }
}