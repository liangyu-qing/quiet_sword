package net.mcreator.yu;

import net.mcreator.yu.Tab.diaoswordTab;
import net.mcreator.yu.client.MyCustomHudOverlay;

import net.mcreator.yu.init.*;

import net.mcreator.yu.item.Yu1Item;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixins;
import net.mcreator.yu.client.compat.oculus.itemoutline.ItemOutlinePostProcessor;

import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;


import java.util.*;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.function.BiConsumer;

@Mod("yu")
public class YuMod {
	public static final Logger LOGGER = LogManager.getLogger(YuMod.class);
	public static final String MODID= "yu";
	public static final Set<UUID> REAL_ENTITIES = new HashSet<>();
	public static final Set<UUID> DEAD_ENTITIES = new HashSet<>();
	public static final Set<String> NO_SPAWN_ENTITIES = new HashSet<>();
	public static final List<Map.Entry<Runnable, Integer>> workQueue = Collections.synchronizedList(new ArrayList<>());
// 在 YuMod 的构造函数中
@SubscribeEvent
public void clientSetup(FMLClientSetupEvent event) {
	LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
	event.enqueueWork(() -> {
		YuMod.LOGGER.info("Registered custom boss bar renderer");
	});
}
	public  static ResourceLocation rl(String path){
		return new ResourceLocation(MODID,path);
	}

	public YuMod() {
		MinecraftForge.EVENT_BUS.register(this);

		yumoditem.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

		modEventBus.addListener(this::setup);

		MinecraftForge.EVENT_BUS.register(this);

		MinecraftForge.EVENT_BUS.addListener(this::registerCommand);

		IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

		YuModSounds.REGISTRY.register(bus);

		diaoswordTab.REGISTRY.register(bus);

		YuModMenus.REGISTRY.register(bus);

	

		Mixins.addConfiguration("mixins.yu.json");

	}
	private void setup(FMLCommonSetupEvent event) {
		TimeDataHandler.NetworkHandler.registerMessages();
	}


	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel PACKET_HANDLER = NetworkRegistry.newSimpleChannel(new ResourceLocation(MODID), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	private static int messageID = 0;
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "yu");





	public static <T> void addNetworkMessage(Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer) {
		PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
		messageID++;
	}



	public static void queueServerWork(int tick, Runnable action) {
		if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER)
			workQueue.add(new AbstractMap.SimpleEntry<>(action, tick));
	}
	public void registerCommand(@NotNull RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal(".kill")
				.then(Commands.argument("targets", EntityArgument.entities()).executes(arguments -> {
					for (Entity entity : EntityArgument.getEntities(arguments, "targets")) {
						Yu1Item.AttackEntity(arguments.getSource().getPlayer(), entity);
					}
					return 0;
				})));
		event.getDispatcher().register(Commands.literal(".unreal")
				.then(Commands.argument("targets", EntityArgument.entities()).executes(arguments -> {
					for (Entity entity : EntityArgument.getEntities(arguments, "targets")) {
						Yu1Item.UnReal(entity);
					}
					return 0;
				})));
	}
	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
	public static class ModVariables {
		@SubscribeEvent
		public static void init(FMLCommonSetupEvent event) {
			addNetworkMessage(SavedDataSyncMessage.class, SavedDataSyncMessage::buffer, SavedDataSyncMessage::new, SavedDataSyncMessage::handler);
		}

		public static class WorldVariables extends SavedData {
			public static final String DATA_NAME = MODID;

			public static @NotNull YuMod.ModVariables.WorldVariables load(CompoundTag tag) {
				WorldVariables data = new WorldVariables();
				data.read(tag);
				return data;
			}

			public void read(CompoundTag nbt) {
			}

			@Override
			public @NotNull CompoundTag save(@NotNull CompoundTag nbt) {
				return nbt;
			}

			static WorldVariables clientSide = new WorldVariables();

			public static WorldVariables get(LevelAccessor world) {
				if (world instanceof ServerLevel level) {
					return level.getDataStorage().computeIfAbsent(WorldVariables::load, ModVariables.WorldVariables::new, DATA_NAME);
				} else {
					return clientSide;
				}
			}
		}

		public static class MapVariables extends SavedData {
			public static final String DATA_NAME = MODID;
			public boolean isNoRespawn = false;

			public static @NotNull YuMod.ModVariables.MapVariables load(CompoundTag tag) {
				MapVariables data = new MapVariables();
				data.read(tag);
				return data;
			}

			public void read(@NotNull CompoundTag nbt) {
				isNoRespawn = nbt.getBoolean("isNoRespawn");
			}

			@Override
			public @NotNull CompoundTag save(@NotNull CompoundTag nbt) {
				nbt.putBoolean("isNoRespawn", isNoRespawn);
				return nbt;
			}

			public void syncData(LevelAccessor world) {
				this.setDirty();
				if (world instanceof Level && !world.isClientSide())
					PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new SavedDataSyncMessage(0, this));
			}

			static MapVariables clientSide = new MapVariables();

			public static MapVariables get(LevelAccessor world) {
				if (world instanceof ServerLevelAccessor serverLevelAcc) {
					return Objects.requireNonNull(serverLevelAcc.getLevel().getServer().getLevel(Level.OVERWORLD)).getDataStorage().computeIfAbsent(MapVariables::load, ModVariables.MapVariables::new, DATA_NAME);
				} else {
					return clientSide;
				}
			}
		}

		public static class SavedDataSyncMessage {
			public int type;
			public SavedData data;

			public SavedDataSyncMessage(@NotNull FriendlyByteBuf buffer) {
				this.type = buffer.readInt();
				this.data = this.type == 0 ? new MapVariables() : new WorldVariables();
				if (this.data instanceof MapVariables _mapvars)
					_mapvars.read(Objects.requireNonNull(buffer.readNbt()));
				else {
					WorldVariables _worldvars = (WorldVariables) this.data;
					_worldvars.read(buffer.readNbt());
				}
			}

			public SavedDataSyncMessage(int type, SavedData data) {
				this.type = type;
				this.data = data;
			}

			public static void buffer(@NotNull YuMod.ModVariables.SavedDataSyncMessage message, @NotNull FriendlyByteBuf buffer) {
				buffer.writeInt(message.type);
				buffer.writeNbt(message.data.save(new CompoundTag()));
			}

			public static void handler(SavedDataSyncMessage message, @NotNull Supplier<NetworkEvent.Context> contextSupplier) {
				NetworkEvent.Context context = contextSupplier.get();
				context.enqueueWork(() -> {
					if (!context.getDirection().getReceptionSide().isServer()) {
						if (message.type == 0)
							MapVariables.clientSide = (MapVariables) message.data;
						else
							WorldVariables.clientSide = (WorldVariables) message.data;
					}
				});
				context.setPacketHandled(true);
			}
		}
	}
	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			List<AbstractMap.SimpleEntry<Runnable, Integer>> actions = new ArrayList<>();
			workQueue.forEach(work -> {
				work.setValue(work.getValue() - 1);
				if (work.getValue() == 0)
					actions.add((AbstractMap.SimpleEntry<Runnable, Integer>) work);
			});
			actions.forEach(e -> e.getKey().run());
			workQueue.removeAll(actions);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onEntityJoin(EntityJoinLevelEvent event) {
		Entity entity = event.getEntity();
		if (!event.getLevel().isClientSide() && YuMod.NO_SPAWN_ENTITIES.contains(entity.getStringUUID())) {
			event.setCanceled(true);
		}
	}


	// 处理服务器任务队列（延迟执行）
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			Iterator<Map.Entry<Runnable, Integer>> iterator = YuMod.workQueue.iterator();
			while (iterator.hasNext()) {
				AbstractMap.SimpleEntry<Runnable, Integer> entry = (AbstractMap.SimpleEntry<Runnable, Integer>) iterator.next();
				int tick = entry.getValue() - 1;
				if (tick <= 0) {
					entry.getKey().run();
					iterator.remove();
				} else {
					YuMod.workQueue.add(new AbstractMap.SimpleEntry<>(entry.getKey(), tick));
					iterator.remove();
				}
			}
		}
	}


	@Mod.EventBusSubscriber(modid = "yu", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public class ClientModEvents {
		@SubscribeEvent
		public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
			event.registerAboveAll("071", new MyCustomHudOverlay());
		}
	}
}
