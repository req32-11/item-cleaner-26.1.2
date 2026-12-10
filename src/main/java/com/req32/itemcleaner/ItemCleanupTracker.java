package com.req32.itemcleaner;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 掉落物倒计时状态机。
 * 服务端和客户端各持有一个实例，同一套判定规则，客户端只做显示、不做删除。
 */
public class ItemCleanupTracker {

    /** 竖直方向的搜索半径（以玩家所处高度为中心）。 */
    private static final int VERTICAL_HALF = 64;

    private int timerTicks = -1;
    private int trackedCount = 0;

    public void reset() {
        timerTicks = -1;
        trackedCount = 0;
    }

    public boolean isActive() {
        return timerTicks >= 0;
    }

    /** 剩余秒数（向上取整），未在倒计时中返回 -1。 */
    public int secondsLeft() {
        return timerTicks < 0 ? -1 : (timerTicks + 19) / 20;
    }

    public int trackedCount() {
        return trackedCount;
    }

    public List<ItemEntity> findItems(Level level, List<? extends Player> players) {
        double half = Config.get().rangeBlocks / 2.0D;
        Map<Integer, ItemEntity> hits = new LinkedHashMap<>();
        for (Player player : players) {
            AABB box = new AABB(
                    player.getX() - half, player.getY() - VERTICAL_HALF, player.getZ() - half,
                    player.getX() + half, player.getY() + VERTICAL_HALF, player.getZ() + half);
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
                hits.putIfAbsent(item.getId(), item);
            }
        }
        return new ArrayList<>(hits.values());
    }

    /**
     * 推进一 tick。
     *
     * @param allowClear true 时到点会真正删除掉落物（仅服务端传 true）
     * @return 本 tick 被清理掉的掉落物（客户端恒为空列表）
     */
    public List<ItemEntity> tick(Level level, List<? extends Player> players, boolean allowClear) {
        Config cfg = Config.get();
        List<ItemEntity> cleared = List.of();

        if (!cfg.enabled || players.isEmpty()) {
            reset();
            return cleared;
        }

        List<ItemEntity> items = findItems(level, players);
        if (items.isEmpty()) {
            reset();
            return cleared;
        }

        trackedCount = items.size();
        if (timerTicks < 0) {
            timerTicks = Math.max(1, cfg.countdownSeconds) * 20;
        } else {
            timerTicks--;
        }

        if (timerTicks <= 0) {
            if (allowClear) {
                for (ItemEntity item : items) {
                    item.discard();
                }
                cleared = items;
            }
            reset();
        }
        return cleared;
    }
}