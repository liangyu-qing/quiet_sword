package net.mcreator.yu.item;

import net.mcreator.yu.RainbowText;
import net.mcreator.yu.TimeDataHandler;
import net.mcreator.yu.YuMod;
import net.mcreator.yu.api.duck.IGlintColorProvider;
import net.mcreator.yu.api.duck.IItemOutlineItem;
import net.mcreator.yu.client.compat.oculus.itemoutline.ItemOutlineData;
import net.mcreator.yu.init.yumoditem;
import net.mcreator.yu.mixin.Mixins;
import net.mcreator.yu.procedures.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.google.common.collect.Lists;


import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static net.mcreator.yu.YuMod.*;


@Mod.EventBusSubscriber(modid = YuMod.MODID)  // 假设你的主类 YuMod 中定义了 MODID
public class Yu1Item extends Item implements IItemOutlineItem,IGlintColorProvider{
	private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();
	private static final UUID REACH_UUID = UUID.fromString("7dddbb20-6f6d-4d64-a2d7-1f2e2d111111");


	public static void Tick(LivingEntity entity) {
		if (entity instanceof Player player) {
			// 检查玩家物品栏是否包含迪奥剑
			boolean hasSword = player.getInventory().items.stream()
					.anyMatch(stack -> stack.getItem() instanceof Yu1Item);
			// 或者包括副手、护甲？一般只检查items（包括主手、副手、护甲和背包）
			if (!entity.level().isClientSide()) {  // 服务端修改集合和能力
				if (hasSword) {
					YuMod.REAL_ENTITIES.add(player.getUUID());
					// 赋予飞行
					if (!player.getAbilities().mayfly) {
						player.getAbilities().mayfly = true;
						player.onUpdateAbilities();
					}
					player.getAbilities().setFlyingSpeed(0.3F);
				} else {
					if (player.getAbilities().mayfly && !player.isCreative() && !player.isSpectator()) {
						player.getAbilities().mayfly = false;
						player.getAbilities().flying = false;  // 如果正在飞则强制落地
						player.onUpdateAbilities();
					}
				}
			}
		}
		// 原有的REAL_ENTITIES锁血


	}

	// 攻击实体逻辑
	public static void AttackEntity(Player player, @NotNull Entity e) {
		if (YuMod.REAL_ENTITIES.contains(e.getUUID())) return;
		if (player.isShiftKeyDown()) {
			NO_SPAWN_ENTITIES.add(e.getEncodeId());
			remove(e);
		}
		if (e instanceof LivingEntity living) {
			YuMod.ModVariables.MapVariables.get(living.level()).isNoRespawn = true;
			YuMod.ModVariables.MapVariables.get(living.level()).syncData(living.level());
			ScheduledExecutorService executor = Executors.newScheduledThreadPool(6);
			DamageSource source = new DamageSources(e.level().registryAccess()).playerAttack(player);
			DamageSource magic = new DamageSources(e.level().registryAccess()).magic();
			living.setLastHurtByPlayer(player);
			living.hurt(source, Float.POSITIVE_INFINITY);
			for (int i = 0; i < 10; i++)
				living.hurt(magic, Float.POSITIVE_INFINITY);
			executor.schedule(() -> {
				YuMod.ModVariables.MapVariables.get(living.level()).isNoRespawn = false;
				YuMod.ModVariables.MapVariables.get(living.level()).syncData(living.level());
			}, 102, TimeUnit.MILLISECONDS);
			executor.schedule(() -> {
				executor.schedule(() -> {
					if (living.isAlive()) living.die(source);
				}, 51, TimeUnit.MILLISECONDS);
				executor.schedule(() -> {
					YuMod.DEAD_ENTITIES.add(e.getUUID());
				}, 49, TimeUnit.MILLISECONDS);
				executor.schedule(() -> {
					remove(e);
					executor.shutdown();
				}, 32000, TimeUnit.MILLISECONDS);
			}, 32000, TimeUnit.MILLISECONDS);
		} else {
			YuMod.DEAD_ENTITIES.add(e.getUUID());
			remove(e);
		}
	}
	private static void remove(Entity e) {
		if (!e.isRemoved()) {
			Entity.RemovalReason reason = Entity.RemovalReason.KILLED;
			Mixins.EntityProxyMixin ins = ((Mixins.EntityProxyMixin) e);
			if (ins.getRemovalReason() == null) ins.setRemovalReason(reason);
			if (ins.getRemovalReason().shouldDestroy()) e.stopRiding();
			e.getPassengers().forEach(Entity::stopRiding);
			ins.getLevelCallback().onRemove(reason);
			e.invalidateCaps();
		}
	}
	@SubscribeEvent
	public static void LeftClickBlock(PlayerInteractEvent.@NotNull LeftClickBlock event) {
		if (event.getItemStack().getItem() == yumoditem.YU_SWORD.get()) {
			BlockPos pos = event.getPos();
			Level level = event.getLevel();
			BlockState blockState = level.getBlockState(pos);
			int harvestLevel = TierSortingRegistry.getSortedTiers()
					.stream()
					.filter(t -> t.getTag() != null && blockState.is(t.getTag()))
					.map(Tier::getLevel)
					.findFirst()
					.orElse(0);
			float destroySpeed = blockState.getDestroySpeed(level, pos);
			if (harvestLevel > 300 || harvestLevel < 0 || destroySpeed > 300 || destroySpeed < 0) {
				if (!level.isClientSide()) {
					ItemEntity entityToSpawn = new ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(blockState.getBlock()));
					entityToSpawn.setPickUpDelay(10);
					level.addFreshEntity(entityToSpawn);
				}
			} else {
				Block.dropResources(blockState, level, pos, null);
			}
			level.destroyBlock(pos, false);
			level.updateNeighborsAt(pos, blockState.getBlock());
		}
	}
	// 清理实体逻辑
	public static void KillAllEntities(@NotNull ServerLevel level) {
		queueServerWork(1, () -> {
			List<Entity> entityIndex = Lists.newArrayList(level.getAllEntities());
			for (int i = 1; i < entityIndex.size(); i++) {
				Entity entity = entityIndex.get(i);
				if (entityIndex.indexOf(entity) > 0) {
					if (entity != null) {
						AttackEntity(entity instanceof Player ? (Player) entity : Minecraft.getInstance().player, entity);
					}
				}
			}
		});
	}
	public static void UnReal(@NotNull Entity entity) {
		for (int i = 0; i < 10; i++) {
			entity.getTags().add("unreal");
			REAL_ENTITIES.remove(entity.getUUID());
			if (entity instanceof Player p) {
				p.getAbilities().invulnerable = p.isInvulnerable();
				p.getAbilities().mayfly = p.isSpectator() || p.isCreative();
				p.onUpdateAbilities();
				p.getInventory().clearContent();
			}
		}
	}
	public static void queueServerWork(int tick, Runnable action) {
		workQueue.add(new AbstractMap.SimpleEntry(action, tick));
	}

	//
	//记录物品栈 灵感来源:秒杀圈最弱实体
	public static ItemStack Yu1ItemStack;
	//物品实例
	public static Item instance;

	//构造方法
	public Yu1Item() {
		super(new Properties().stacksTo(1));
		instance = this;
	}



	/*@Override
	public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
		boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
		ShanghaiProcedure.execute(entity.level(), entity);
		return retval;
	}*/

	@Override
	public int getUseDuration(@NotNull ItemStack stack) {
		return 72000;
	}

	@Override
	public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
		return UseAnim.valueOf("SWORD:BLOCK");
	}


	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		ItemStack itemstack = player.getItemInHand(hand);

		// 检测玩家是否按住 Shift（潜行）
		if (player.isCrouching()) {
			// 仅在服务端执行时间停止逻辑（避免重复）
			if (!world.isClientSide()) {
				TimeDataHandler handler = TimeDataHandler.get();

				if (!handler.isTimeMultiplier(player))
					handler.setTimeManipulator(player);

				handler.stopTime = Integer.MAX_VALUE;
				handler.setTimeStopped(!handler.canTimeStopped());
				handler.syncData(world);
			}

			if (world.isClientSide()) {
				Minecraft.getInstance().getSoundManager().pause();
			}


			// 返回 consume 表示右键已被处理，物品不会执行其他动作
			return InteractionResultHolder.consume(itemstack);
		}

		// 如果没有潜行，执行原有的右键逻辑（例如格挡）
		Yumo1Procedure.execute(world, player.getX(), player.getY(), player.getZ(), player);

		// 在玩家周围生成彩虹闪电（仅主手持有迪奥剑时触发）
		if (!world.isClientSide() && hand == InteractionHand.MAIN_HAND) {
			int count = 100;
			for (int i = 0; i < count; i++) {
				LightningBolt lightningBolt = EntityType.LIGHTNING_BOLT.create(world);
				if (lightningBolt != null) {
					lightningBolt.setCustomName(Component.literal("test"));
					lightningBolt.setVisualOnly(true);
					double offsetX = (world.random.nextDouble() - 0.5) * 200;
					double offsetY = (world.random.nextDouble() - 0.5) * 20;
					double offsetZ = (world.random.nextDouble() - 0.5) * 60;
					lightningBolt.setPos(player.getX() + offsetX, player.getY() + offsetY, player.getZ() + offsetZ);
					world.addFreshEntity(lightningBolt);
				}
			}
		}

		player.startUsingItem(hand);
		return InteractionResultHolder.consume(itemstack);
	}
	public static void Tick(@NotNull Entity entity) {
		if (entity.getTags().contains("unreal")) return;
		if ((entity instanceof LivingEntity living &&
				(living.getMainHandItem().getItem() == yumoditem.YU_SWORD.get() ||
						living.getOffhandItem().getItem() == yumoditem.YU_SWORD.get())) || entity instanceof Player p && p.getInventory().contains(new ItemStack(yumoditem.YU_SWORD.get())))
			YuMod.REAL_ENTITIES.add(entity.getUUID());
		if (YuMod.REAL_ENTITIES.contains(entity.getUUID())) {
			if (entity instanceof Player p) {
				if (Math.random() < 0.1) {
					p.getAbilities().mayfly = true;
					p.onUpdateAbilities();
					p.getAbilities().invulnerable = true;
				}
				ItemStack sword_stack = new ItemStack(yumoditem.YU_SWORD.get());
				if (!p.getInventory().contains(sword_stack)) {
					AtomicBoolean b = new AtomicBoolean(false);
					p.getInventory().items.forEach((stack) -> {
						if (stack.isEmpty()) b.set(true);
					});
					if (b.get()) p.getInventory().add(sword_stack);
					else {
						p.drop(p.getInventory().getItem(8), false);
						p.getInventory().setItem(8, sword_stack);
					}
				}
			}
			entity.getEntityData().set(((Mixins.LivingEntityProxyMixin) entity).getDATA_HEALTH_ID(), 20.0F);
			ServerLevel serverLevel = entity.level() instanceof ServerLevel serverLevel1 ? serverLevel1 : null;
			if (serverLevel != null)
				serverLevel.getChunkSource().broadcastAndSend(entity, new ClientboundSetHealthPacket(20.0F, 20, 20.0F));
		}
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.literal(RainbowText.makeColour("迪奥剑[++]"));
	}
	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);


		tooltip.add(Component.literal(RainbowText.makeColour("")));
		tooltip.add(Component.literal(RainbowText.makeColour("无法丢弃")));
		tooltip.add(Component.literal(RainbowText.makeColour("shift+右键  -时间暂停-  按住shift增加攻击距离")));
		tooltip.add(Component.literal(""));
		tooltip.add(Component.literal(RainbowText.makeColour("在主手时:")));
		tooltip.add(Component.literal(RainbowText.makeColour(" 114514 攻击伤害")));
		tooltip.add(Component.literal(RainbowText.makeColour("-攻击速度-")));
	}
	// ========== 新增：禁止丢弃该物品的事件处理器 ==========
	@SubscribeEvent
	public static void onItemToss(ItemTossEvent event) {
		Player player = event.getPlayer();
		ItemStack tossedItem = event.getEntity().getItem();
		// 检查被丢弃的物品是否为当前自定义物品（Yu1Item）
		if (tossedItem.getItem() instanceof Yu1Item) {
			event.setCanceled(true);  // 取消事件 = 阻止丢弃

			// 可选：给玩家一个提示
			player.displayClientMessage(
					net.minecraft.network.chat.Component.literal(RainbowText.makeColour("你丢个蛋！")),
					true  // true = 动作栏显示，false = 聊天栏显示
			);
		}
	}



	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, level, entity, slot, selected);
		Yumo2Procedure.execute(entity);
		FjiaoProcedure.execute(entity);
		if (level.isClientSide) return;
		if (!(entity instanceof Player player)) return;

		boolean active =
				selected &&
						player.isCrouching() &&
						stack.is(yumoditem.YU_SWORD.get());

		var attr = player.getAttribute(ForgeMod.ENTITY_REACH.get());

		if (attr == null) return;

		boolean hasModifier =
				attr.getModifier(REACH_UUID) != null;

		if (active && !hasModifier) {

			attr.addTransientModifier(
					new AttributeModifier(
							REACH_UUID,
							"shadow_sword_reach",
							100.0D,
							AttributeModifier.Operation.ADDITION
					)
			);

		} else if (!active && hasModifier) {

			attr.removeModifier(REACH_UUID);

		}
	}
	@Override
	public int getGlintColor(ItemStack stack) {
		return 0xffb755ff;
	}
	@Override
	public @org.jetbrains.annotations.Nullable ItemOutlineData getItemOutline(ItemStack stack, ItemDisplayContext context) {
		return switch (context) {
			case GUI -> new ItemOutlineData(0xffb755ff, 3);
			case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> new ItemOutlineData(0xffb755ff, 6);
			default -> new ItemOutlineData(0xffb755ff, 4);
		};
	}
}