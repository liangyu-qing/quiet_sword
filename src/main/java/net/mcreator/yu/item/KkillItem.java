
package net.mcreator.yu.item;

import net.mcreator.yu.RainbowText;
import net.mcreator.yu.procedures.JjdjianProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.List;

public class KkillItem extends Item {
	public KkillItem() {
		super(new Properties().stacksTo(64).fireResistant().rarity(Rarity.COMMON));
	}

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(itemstack, world, entity, slot, selected);
		JjdjianProcedure.execute(world, entity);
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.literal(RainbowText.makeColour("kill"));
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);


		tooltip.add(Component.literal(RainbowText.makeColour("我希望你知道在干什么")));
	}
}
