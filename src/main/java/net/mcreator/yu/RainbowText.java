package net.mcreator.yu;//你的文件路径


import net.minecraft.ChatFormatting;

/**
 * RainbowText类 - 用于生成彩虹色文本效果
 * 文件名应为RainbowText.java
 */
public class RainbowText//你的文件名称
{
    /**
     * 定义彩虹色的颜色数组
     * 包含红、金、黄、绿、青、蓝、紫七种颜色
     */
    private static final ChatFormatting[] colour = new ChatFormatting[] {
            ChatFormatting.RED, ChatFormatting.GOLD, ChatFormatting.YELLOW, ChatFormatting.GREEN, ChatFormatting.AQUA, ChatFormatting.BLUE, ChatFormatting.LIGHT_PURPLE };

    /**
     * 格式化文本为彩虹色效果
     * @param input 需要格式化的原始文本
     * @param colours 使用的颜色数组
     * @param delay 颜色变化的速度延迟值
     * @return 格式化后的彩虹色文本字符串
     */
    public static String formatting(String input, ChatFormatting[] colours, double delay)
    {
        // 创建StringBuilder用于构建结果字符串，初始容量设为输入长度的3倍
        StringBuilder sb = new StringBuilder(input.length() * 3);
        // 确保延迟值不为0，避免除以0的错误
        if (delay <= 0.0D) {
            delay = 0.001D;
        }
        // 计算颜色偏移量，基于当前时间和延迟值
        int offset = (int)Math.floor((System.currentTimeMillis() & 0x3FFF) / delay) % colours.length;
        // 遍历输入文本的每个字符
        for (int i = 0; i < input.length(); i++)
        {
            char c = input.charAt(i);
            // 根据当前字符位置和偏移量选择对应的颜色
            sb.append(colours[((colours.length + i - offset) % colours.length)].toString());
            // 添加带颜色的字符到结果字符串
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * 使用默认颜色和延迟值创建彩虹色文本
     * @param input 需要格式化的原始文本
     * @return 彩虹色文本字符串
     */
    public static String makeColour(String input)
    {
        // 调用formatting方法，使用默认颜色数组和延迟值80.0D
        return formatting(input, colour, 80.0D);
    }
}