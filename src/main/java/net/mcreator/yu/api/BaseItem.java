package net.mcreator.yu.api;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/**
 * Author cnlimiter
 * CreateTime 2023/6/14 18:22
 * Name BaseItem
 * Description 基础物品类，继承自Item类，提供了物品的基本功能
 */

public class BaseItem extends Item {
    /**
     * 构造方法1：创建一个具有默认属性的基础物品
     */
    public BaseItem() {
        super(new Properties());
    }

    /**
     * 构造方法2：创建一个具有自定义属性的基础物品
     * @param properties 属性修改函数，用于自定义物品属性
     */
    public BaseItem(Function<Properties, Properties> properties) {
        super(properties.apply(new Properties()));
    }

    /**
     * 右键点击物品时的默认行为
     * @param world 世界对象
     * @param player 玩家对象
     * @param hand 交互使用的手（主手或副手）
     * @return 交互结果，默认为通过交互但不执行任何操作
     */
    public @NotNull InteractionResultHolder<ItemStack> rightClick(@NotNull Level world, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return InteractionResultHolder.pass(stack);
    }

    /**
     * 重写物品的use方法，添加潜行状态下的特殊行为
     * @param pLevel 当前世界
     * @param pPlayer 操作的玩家
     * @param pUsedHand 使用的手
     * @return 交互结果：如果玩家潜行则调用右键点击方法，否则调用父类的use方法
     */
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level pLevel, @NotNull Player pPlayer, @NotNull InteractionHand pUsedHand) {
        if (pPlayer.isCrouching()) return rightClick(pLevel, pPlayer, pUsedHand);
        return super.use(pLevel, pPlayer, pUsedHand);
    }
}