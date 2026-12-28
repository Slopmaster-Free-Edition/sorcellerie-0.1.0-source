package fr.sorcellerie;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Remembers on each player the last bed they slept in, for the Taglock Kit. */
public final class BedMemory {
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isSleeping()) {
            player.getSleepingPos().ifPresent(pos -> {
                player.getPersistentData().putString("sorcellerie_bed", key(player, pos));
                player.getPersistentData().putLong("sorcellerie_bed_time", player.level().getGameTime());
            });
        }
    }

    /** The most recent online sleeper of the bed at this position (either half), or null. */
    static ServerPlayer lastSleeper(ServerPlayer user, BlockPos bed) {
        ServerPlayer found = null;
        long latest = Long.MIN_VALUE;
        for (ServerPlayer player : user.level().getServer().getPlayerList().getPlayers()) {
            String slept = player.getPersistentData().getStringOr("sorcellerie_bed", "");
            long time = player.getPersistentData().getLongOr("sorcellerie_bed_time", 0L);
            boolean same = slept.equals(key(user, bed)) || slept.equals(key(user, bed.north()))
                    || slept.equals(key(user, bed.south())) || slept.equals(key(user, bed.east()))
                    || slept.equals(key(user, bed.west()));
            if (same && time > latest) {
                found = player;
                latest = time;
            }
        }
        return found;
    }

    private static String key(ServerPlayer player, BlockPos pos) {
        return player.level().dimension() + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    private BedMemory() {}
}
