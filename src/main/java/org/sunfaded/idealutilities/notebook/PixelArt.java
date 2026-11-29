package org.sunfaded.idealutilities.notebook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * #7 Detour Research Notebook drawing ({@code idealutilities:pixel_art}): 16x16 colour numbers, row by row.
 * 0 = transparent, 1..16 = {@link DyeColor} id + 1 (palette = minecraft_dye_16, 仮). Both codecs reject
 * anything else, so a bad save file or packet can never produce an out-of-range drawing.
 */
public final class PixelArt {
    public static final int SIZE = 16;
    public static final int CELLS = SIZE * SIZE;
    public static final int TRANSPARENT = 0;
    public static final int COLORS = DyeColor.values().length; // 16

    public static final Codec<PixelArt> CODEC = Codec.BYTE_BUFFER.comapFlatMap(PixelArt::decode,
            art -> ByteBuffer.wrap(art.pixels.clone()));
    public static final StreamCodec<ByteBuf, PixelArt> STREAM_CODEC = ByteBufCodecs.byteArray(CELLS).map(bytes -> {
        if (!isValid(bytes)) {
            throw new DecoderException("Invalid pixel art");
        }
        return new PixelArt(bytes);
    }, art -> art.pixels.clone());

    private final byte[] pixels;

    private PixelArt(byte[] pixels) {
        this.pixels = pixels;
    }

    /** Copies and validates; throws IllegalArgumentException on a bad array. */
    public static PixelArt of(byte[] pixels) {
        if (!isValid(pixels)) {
            throw new IllegalArgumentException("Invalid pixel art");
        }
        return new PixelArt(pixels.clone());
    }

    public static boolean isValid(byte[] pixels) {
        if (pixels == null || pixels.length != CELLS) {
            return false;
        }
        for (byte b : pixels) {
            if (b < TRANSPARENT || b > COLORS) {
                return false;
            }
        }
        return true;
    }

    private static DataResult<PixelArt> decode(ByteBuffer buffer) {
        byte[] bytes = new byte[buffer.remaining()];
        buffer.duplicate().get(bytes);
        return isValid(bytes) ? DataResult.success(new PixelArt(bytes))
                : DataResult.error(() -> "Pixel art must be " + CELLS + " values in 0.." + COLORS);
    }

    public int get(int x, int y) {
        return pixels[y * SIZE + x];
    }

    public byte[] toArray() {
        return pixels.clone();
    }

    public boolean isBlank() {
        for (byte b : pixels) {
            if (b != TRANSPARENT) {
                return false;
            }
        }
        return true;
    }

    /** Opaque ARGB for a colour number (1..16); 0 for transparent. */
    public static int argb(int color) {
        if (color <= TRANSPARENT || color > COLORS) {
            return 0;
        }
        return 0xFF000000 | (DyeColor.byId(color - 1).getTextureDiffuseColor() & 0xFFFFFF);
    }

    // value semantics: data components are compared with equals()
    @Override
    public boolean equals(Object o) {
        return o instanceof PixelArt other && Arrays.equals(pixels, other.pixels);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(pixels);
    }
}
