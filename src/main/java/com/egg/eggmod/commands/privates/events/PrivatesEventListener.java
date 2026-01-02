package com.egg.eggmod.commands.privates.events;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.commands.privates.config.Claim;
import com.egg.eggmod.commands.privates.config.ClaimsManager;
import com.egg.eggmod.commands.privates.utils.PrivateWarningDisplay;
import com.egg.eggmod.utils.PlacedBlockTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class PrivatesEventListener {

    // --- СИСТЕМА ПЛАНИРОВЩИКА (аналог scheduleInTicks) ---
    private static class ScheduledTask {
        int ticksRemaining;
        Runnable action;

        public ScheduledTask(int ticks, Runnable action) {
            this.ticksRemaining = ticks;
            this.action = action;
        }
    }

    // Используем потокобезопасный список, чтобы избежать ошибок при добавлении
    private static final List<ScheduledTask> tasks = new CopyOnWriteArrayList<>();

    // Метод для вызова из других классов
    public static void schedule(int ticks, Runnable action) {
        tasks.add(new ScheduledTask(ticks, action));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (tasks.isEmpty()) return;

        for (ScheduledTask task : tasks) {
            task.ticksRemaining--;
            if (task.ticksRemaining <= 0) {
                try {
                    task.action.run();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                tasks.remove(task);
            }
        }
    }
    // -----------------------------------------------------

    private static final Set<ResourceLocation> INTERACTIVE_BLOCKS = new HashSet<>();

    static {
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:chest"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:trapped_chest"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:barrel"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:furnace"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:blast_furnace"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:smoker"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:shulker_box"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:hopper"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:dispenser"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:dropper"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:oak_fence_gate"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:lever"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:stone_button"));
        INTERACTIVE_BLOCKS.add(ResourceLocation.parse("minecraft:oak_button"));
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        ServerPlayer player = (ServerPlayer) event.getPlayer();

        String playerUUID = player.getStringUUID().toLowerCase();
        BlockPos pos = event.getPos();

        // Удаление из трекера теперь происходит в хендлерах навыков
        // для гарантии правильного порядка проверки

        Claim claim = ClaimsManager.getClaimAt(pos.getX(), pos.getY(), pos.getZ());
        if (claim != null && !claim.hasAccess(playerUUID)) {
            PrivateWarningDisplay.showPrivateWarning(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, claim.ownerName);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        String playerUUID = player.getStringUUID().toLowerCase();
        BlockPos pos = event.getPos();

        // Регистрируем блок как поставленный игроком
        PlacedBlockTracker.markAsPlaced(level, pos, player);

        Claim claim = ClaimsManager.getClaimAt(pos.getX(), pos.getY(), pos.getZ());
        if (claim != null && !claim.hasAccess(playerUUID)) {
            PrivateWarningDisplay.showPrivateWarning(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, claim.ownerName);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        String playerUUID = player.getStringUUID().toLowerCase();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());

        if (!INTERACTIVE_BLOCKS.contains(id)) return;

        Claim claim = ClaimsManager.getClaimAt(pos.getX(), pos.getY(), pos.getZ());
        if (claim != null && !claim.hasAccess(playerUUID)) {
            PrivateWarningDisplay.showPrivateWarning(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, claim.ownerName);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        List<BlockPos> affectedBlocks = event.getAffectedBlocks();
        Entity exploderEntity = event.getExplosion().getDirectSourceEntity();
        ServerPlayer exploderPlayer = (exploderEntity instanceof ServerPlayer sp) ? sp : null;
        String exploderUUID = (exploderPlayer != null) ? exploderPlayer.getStringUUID().toLowerCase() : null;

        Iterator<BlockPos> it = affectedBlocks.iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            Claim claim = ClaimsManager.getClaimAt(pos.getX(), pos.getY(), pos.getZ());

            if (claim != null) {
                boolean allowed = (exploderUUID != null && claim.hasAccess(exploderUUID));
                if (!allowed) {
                    it.remove();
                    if (exploderPlayer != null) {
                        exploderPlayer.displayClientMessage(Component.literal("§cВы не можете взрывать чужие владения!"), false);
                    }
                }
            }
        }
    }
}
