package net.mcreator.yu.procedures;

import net.mcreator.yu.init.yumoditem;
import net.mcreator.yu.item.YumohujiItem;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.registries.Registries;


import java.util.List;
import java.util.Comparator;

public class Yumo5Procedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		{
			final Vec3 _center = new Vec3(x, y, z);
			List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(100 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
			for (Entity entityiterator : _entfound) {
				if (entityiterator instanceof Player _playerHasItem ? _playerHasItem.getInventory().contains(new ItemStack(	yumoditem.YUMOHUJI_CHESTPLATE.get())) : false) {
					entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)), 0);
					entityiterator.clearFire();
					if (entity instanceof Player _player)
						_player.getFoodData().setFoodLevel((int) Double.POSITIVE_INFINITY);
					if (entity instanceof LivingEntity _entity)
						_entity.setHealth((float) ((entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) + Double.POSITIVE_INFINITY));
					if (entity instanceof LivingEntity _entity)
						_entity.setHealth((float) ((entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) + (entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1)));
					if (entity instanceof LivingEntity _entity)
						_entity.removeAllEffects();
					entity.clearFire();
				} else {
					entityiterator.setSecondsOnFire(99999);
					entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)), entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1);
					if (entityiterator instanceof LivingEntity _entity)
						_entity.setHealth((float) ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) - Double.POSITIVE_INFINITY));
					if (entityiterator instanceof LivingEntity _entity)
						_entity.setHealth((float) ((entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) - Double.POSITIVE_INFINITY));
					if (entityiterator instanceof LivingEntity _entity)
						_entity.removeAllEffects();
					if (entityiterator instanceof Player _player)
						_player.getInventory().clearContent();
					if (!entityiterator.level().isClientSide())
						entityiterator.discard();
				}
				if (entityiterator instanceof Player _player) {
					_player.getAbilities().mayfly = (entityiterator instanceof Player _playerHasItem ? _playerHasItem.getInventory().contains(new ItemStack(yumoditem.YUMOHUJI_CHESTPLATE.get())) : false);
					_player.onUpdateAbilities();
				}
			}
		}
	}
}
