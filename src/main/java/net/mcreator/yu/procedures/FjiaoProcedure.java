package net.mcreator.yu.procedures;

import net.minecraft.world.entity.Entity;

public class FjiaoProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		entity.getPersistentData().putBoolean("yuyu", true);
	}
}
