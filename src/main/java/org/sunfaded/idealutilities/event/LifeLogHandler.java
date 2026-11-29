package org.sunfaded.idealutilities.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import org.sunfaded.idealutilities.Idealutilities;
import org.sunfaded.idealutilities.lifelog.LifeLog;
import org.sunfaded.idealutilities.lifelog.LifeLogEntry;
import org.sunfaded.idealutilities.registry.ModAttachments;

import java.util.Optional;

/**
 * #8 Life Log to the Dream (SPEC §5): records first spawn, deaths and beds for every player, whether or
 * not they hold the item (recording_requires_item = false). The item only opens the list.
 */
@EventBusSubscriber(modid = Idealutilities.MODID)
public final class LifeLogHandler {
    private LifeLogHandler() {
    }

    /** First spawn: the first login with an empty log (also the first login after adding the mod). */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && log(player).isEmpty()) {
            add(player, new LifeLogEntry(LifeLogEntry.Type.FIRST_SPAWN, player.level().dimension(),
                    player.blockPosition(), day(player), Optional.empty(), Optional.empty()));
        }
    }

    /** Lowest priority: only record deaths that really happen (not cancelled by another mod). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        DamageSource source = event.getSource();
        String key = "death.attack." + source.type().msgId();
        Optional<String> killer;
        Entity attacker = source.getEntity() != null ? source.getEntity() : source.getDirectEntity();
        if (attacker != null) {
            killer = Optional.of(attacker.getDisplayName().getString());
        } else {
            LivingEntity credit = player.getKillCredit();
            killer = credit != null ? Optional.of(credit.getDisplayName().getString()) : Optional.empty();
            if (credit != null) {
                key += ".player"; // same rule as DamageSource#getLocalizedDeathMessage
            }
        }
        add(player, new LifeLogEntry(LifeLogEntry.Type.DEATH, player.level().dimension(), player.blockPosition(),
                day(player), Optional.of(key), killer));
    }

    /**
     * Bed: the respawn point was set on a bed. Respawn anchors and /spawnpoint are not beds and are
     * skipped. A repeat of the same bed right after itself (e.g. sleeping there again, or the respawn
     * re-applying it) is merged into one record.
     */
    @SubscribeEvent
    public static void onSetSpawn(PlayerSetSpawnEvent event) {
        Player player = event.getEntity();
        BlockPos pos = event.getNewSpawn();
        MinecraftServer server = player.getServer();
        if (pos == null || server == null) {
            return;
        }
        ServerLevel level = server.getLevel(event.getSpawnLevel());
        if (level == null || !level.getBlockState(pos).is(BlockTags.BEDS)) {
            return;
        }
        LifeLogEntry entry = new LifeLogEntry(LifeLogEntry.Type.SLEEP, event.getSpawnLevel(), pos, day(player),
                Optional.empty(), Optional.empty());
        LifeLogEntry last = log(player).last();
        if (last != null && last.type() == LifeLogEntry.Type.SLEEP && last.samePlace(entry)) {
            return;
        }
        add(player, entry);
    }

    public static LifeLog log(Player player) {
        return player.getData(ModAttachments.LIFE_LOG);
    }

    private static void add(Player player, LifeLogEntry entry) {
        player.setData(ModAttachments.LIFE_LOG, log(player).with(entry));
    }

    private static long day(Player player) {
        MinecraftServer server = player.getServer();
        long time = server != null ? server.overworld().getDayTime() : player.level().getDayTime();
        return time / 24000L + 1;
    }
}
