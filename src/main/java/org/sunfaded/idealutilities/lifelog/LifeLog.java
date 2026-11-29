package org.sunfaded.idealutilities.lifelog;

import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.List;

/**
 * #8 Life Log: all records of one player, oldest first. Immutable; {@link #with} returns a copy.
 * Stored as the player data attachment {@code idealutilities:life_log} (registry/ModAttachments).
 */
public record LifeLog(List<LifeLogEntry> entries) {
    public static final LifeLog EMPTY = new LifeLog(List.of());
    public static final Codec<LifeLog> CODEC = LifeLogEntry.CODEC.listOf().xmap(LifeLog::new, LifeLog::entries);

    public LifeLog {
        entries = List.copyOf(entries);
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public LifeLogEntry last() {
        return entries.isEmpty() ? null : entries.get(entries.size() - 1);
    }

    public LifeLog with(LifeLogEntry entry) {
        List<LifeLogEntry> list = new ArrayList<>(entries);
        list.add(entry);
        return new LifeLog(list);
    }
}
