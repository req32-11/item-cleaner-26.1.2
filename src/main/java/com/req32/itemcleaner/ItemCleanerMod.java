package com.req32.itemcleaner;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

@Mod(ItemCleanerMod.MODID)
public class ItemCleanerMod {

    public static final String MODID = "itemcleaner";

    /** 服务端逻辑用的倒计时追踪器（真正负责删除掉落物）。 */
    public static final ItemCleanupTracker SERVER_TRACKER = new ItemCleanupTracker();

    public ItemCleanerMod(IEventBus modBus, ModContainer container) {
        Config.get();

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            com.req32.itemcleaner.client.ItemCleanerClient.init(modBus);
        }

        NeoForge.EVENT_BUS.addListener(ItemCleanerMod::onServerTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> SERVER_TRACKER.reset());
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        Config cfg = Config.get();
        if (!cfg.enabled) {
            SERVER_TRACKER.reset();
            return;
        }

        for (ServerLevel level : server.getAllLevels()) {
            List<ServerPlayer> players = level.players();
            if (players.isEmpty()) {
                continue;
            }
            List<ItemEntity> cleared = SERVER_TRACKER.tick(level, new ArrayList<>(players), true);
            if (!cleared.isEmpty()) {
                Component msg = Component.translatable("itemcleaner.msg.cleared", cleared.size());
                for (ServerPlayer player : players) {
                    player.sendSystemMessage(msg);
                }
            }
        }
    }
}