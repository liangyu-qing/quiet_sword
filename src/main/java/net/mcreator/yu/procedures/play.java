package net.mcreator.yu.procedures; // 请根据你的实际包名调整

import net.mcreator.yu.YuMod;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.ChatFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = YuMod.MODID, value = Dist.CLIENT)
public class play { // <-- 关键：必须有显式的类声明

    // 触发物品
    private static final Item TRIGGER_ITEM = Items.DIAMOND_SWORD;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // 你的 tick 事件代码...
    }

    // 获取或创建队伍的方法，必须放在类内部
    public static Team getOrCreateColoredTeam(ServerLevel level, String colorName, ChatFormatting color) {
        Scoreboard scoreboard = level.getScoreboard();
        Team team = scoreboard.getPlayerTeam(colorName);
        if (team == null) {
            team = scoreboard.addPlayerTeam(colorName);
            ((PlayerTeam) team).setColor(color);
        }
        return team;
    }

    // 你的其他辅助方法...
}