package org.sunfaded.idealutilities.lifelog;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.function.IntFunction;

/**
 * One #8 Life Log record.
 *
 * @param day        world day (overworld day time / 24000, plus 1: the first day is day 1)
 * @param deathKey   death only: translation key of the death message ({@code death.attack.<msgId>} or
 *                   {@code .player}), translated on display with the viewer as %1$s
 * @param killer     death only: display name of the attacker / kill credit at the time (%2$s)
 */
public record LifeLogEntry(Type type, ResourceKey<Level> dimension, BlockPos pos, long day,
                           Optional<String> deathKey, Optional<String> killer) {

    public enum Type implements StringRepresentable {
        FIRST_SPAWN("first_spawn"),
        DEATH("death"),
        SLEEP("sleep");

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
        private static final IntFunction<Type> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, Type> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);

        private final String name;

        Type(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final Codec<LifeLogEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
            Type.CODEC.fieldOf("type").forGetter(LifeLogEntry::type),
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(LifeLogEntry::dimension),
            BlockPos.CODEC.fieldOf("pos").forGetter(LifeLogEntry::pos),
            Codec.LONG.fieldOf("day").forGetter(LifeLogEntry::day),
            Codec.STRING.optionalFieldOf("death_key").forGetter(LifeLogEntry::deathKey),
            Codec.STRING.optionalFieldOf("killer").forGetter(LifeLogEntry::killer)
    ).apply(i, LifeLogEntry::new));

    public static final StreamCodec<ByteBuf, LifeLogEntry> STREAM_CODEC = StreamCodec.composite(
            Type.STREAM_CODEC, LifeLogEntry::type,
            ResourceKey.streamCodec(Registries.DIMENSION), LifeLogEntry::dimension,
            BlockPos.STREAM_CODEC, LifeLogEntry::pos,
            ByteBufCodecs.VAR_LONG, LifeLogEntry::day,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), LifeLogEntry::deathKey,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), LifeLogEntry::killer,
            LifeLogEntry::new);

    public boolean samePlace(LifeLogEntry other) {
        return dimension.equals(other.dimension) && pos.equals(other.pos);
    }
}
