package net.mcreator.yu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraft.Util;

public class MyCustomHudOverlay implements IGuiOverlay {
    private static final ResourceLocation HUD_ICON = new ResourceLocation("yu", "textures/031.png");

    // 单帧绘制尺寸
    private static final int FRAME_WIDTH = 42;
    private static final int FRAME_HEIGHT = 40;

    // 动画参数
    private static final int FRAME_COUNT = 6;          // 总帧数
    private static final long FRAME_DURATION_MS = 50;   // 每帧持续时间（毫秒）

    // 绕屏幕一圈所需时间（毫秒）
    private static final long CYCLE_TIME_MS = 10_0000;

    @Override
    public void render(net.minecraftforge.client.gui.overlay.ForgeGui gui, GuiGraphics guiGraphics,
                       float partialTick, int screenWidth, int screenHeight) {
        // ===== 1. 计算当前帧 =====
        long now = Util.getMillis();
        int frameIndex = (int) ((now / FRAME_DURATION_MS) % FRAME_COUNT);

        // ===== 2. 计算图片位置（沿窗口边缘移动）=====
        float progress = (now % CYCLE_TIME_MS) / (float) CYCLE_TIME_MS;

        int halfW = FRAME_WIDTH / 2;
        int halfH = FRAME_HEIGHT / 2;
        int minX = halfW;
        int maxX = screenWidth - halfW;
        int minY = halfH;
        int maxY = screenHeight - halfH;

        float perimeter = 2 * (maxX - minX) + 2 * (maxY - minY);
        float dist = progress * perimeter;

        float topLen = maxX - minX;
        float rightLen = maxY - minY;
        float bottomLen = maxX - minX;

        float centerX, centerY;
        if (dist < topLen) {
            centerX = minX + dist;
            centerY = minY;
        } else if (dist < topLen + rightLen) {
            centerX = maxX;
            centerY = minY + (dist - topLen);
        } else if (dist < topLen + rightLen + bottomLen) {
            centerX = maxX - (dist - topLen - rightLen);
            centerY = maxY;
        } else {
            centerX = minX;
            centerY = maxY - (dist - topLen - rightLen - bottomLen);
        }

        int drawX = (int) (centerX - halfW);
        int drawY = (int) (centerY - halfH);

        // ===== 3. 绘制当前帧 =====
        // 纹理总宽度 = 单帧宽度 × 总帧数
        int textureWidth = FRAME_WIDTH ;
        int textureHeight = FRAME_HEIGHT  * FRAME_COUNT;

        // 选择当前帧对应的 UV 偏移
        int uOffset = 0;
        int vOffset = frameIndex * FRAME_HEIGHT;

        guiGraphics.blit(HUD_ICON, drawX, drawY,
                uOffset, vOffset,
                FRAME_WIDTH, FRAME_HEIGHT,
                textureWidth, textureHeight);
    }
}