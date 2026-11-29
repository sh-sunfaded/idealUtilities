package org.sunfaded.idealutilities.notebook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;
import org.sunfaded.idealutilities.item.ItemValues;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * #7 notebook pages ({@code idealutilities:notebook_pages}): page index (0 .. PAGES-1) -> drawing.
 * Sparse: blank pages are not stored. Both codecs reject out-of-range or duplicate page numbers.
 */
public final class NotebookPages {
    public static final int PAGES = ItemValues.NOTEBOOK_PAGES;
    public static final NotebookPages EMPTY = new NotebookPages(Map.of());

    private record Page(int page, PixelArt art) {
        static final Codec<Page> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("page").forGetter(Page::page),
                PixelArt.CODEC.fieldOf("art").forGetter(Page::art)
        ).apply(i, Page::new));
        static final StreamCodec<ByteBuf, Page> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Page::page, PixelArt.STREAM_CODEC, Page::art, Page::new);
    }

    public static final Codec<NotebookPages> CODEC = Page.CODEC.listOf().comapFlatMap(
            list -> {
                String error = check(list);
                return error == null ? DataResult.success(fromList(list)) : DataResult.error(() -> error);
            },
            NotebookPages::toList);

    public static final StreamCodec<ByteBuf, NotebookPages> STREAM_CODEC =
            Page.STREAM_CODEC.apply(ByteBufCodecs.list(PAGES)).map(list -> {
                String error = check(list);
                if (error != null) {
                    throw new DecoderException(error);
                }
                return fromList(list);
            }, NotebookPages::toList);

    private final Map<Integer, PixelArt> pages; // sorted, unmodifiable

    private NotebookPages(Map<Integer, PixelArt> pages) {
        this.pages = Collections.unmodifiableMap(new TreeMap<>(pages));
    }

    @Nullable
    private static String check(List<Page> list) {
        boolean[] seen = new boolean[PAGES];
        for (Page p : list) {
            if (p.page() < 0 || p.page() >= PAGES) {
                return "Page " + p.page() + " out of range 0.." + (PAGES - 1);
            }
            if (seen[p.page()]) {
                return "Duplicate page " + p.page();
            }
            seen[p.page()] = true;
        }
        return null;
    }

    private static NotebookPages fromList(List<Page> list) {
        Map<Integer, PixelArt> map = new TreeMap<>();
        for (Page p : list) {
            if (!p.art().isBlank()) {
                map.put(p.page(), p.art());
            }
        }
        return new NotebookPages(map);
    }

    private List<Page> toList() {
        List<Page> list = new ArrayList<>();
        pages.forEach((page, art) -> list.add(new Page(page, art)));
        return list;
    }

    public static boolean isValidPage(int page) {
        return page >= 0 && page < PAGES;
    }

    /** The drawing on a page, or null if the page is blank. */
    @Nullable
    public PixelArt get(int page) {
        return pages.get(page);
    }

    /** A copy with one page replaced; a blank drawing clears the page. */
    public NotebookPages with(int page, PixelArt art) {
        Map<Integer, PixelArt> map = new TreeMap<>(pages);
        if (art.isBlank()) {
            map.remove(page);
        } else {
            map.put(page, art);
        }
        return new NotebookPages(map);
    }

    public boolean isEmpty() {
        return pages.isEmpty();
    }

    public int drawnCount() {
        return pages.size();
    }

    /** The lowest-numbered drawn page, or null. */
    @Nullable
    public PixelArt firstDrawn() {
        return pages.isEmpty() ? null : pages.values().iterator().next();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof NotebookPages other && pages.equals(other.pages);
    }

    @Override
    public int hashCode() {
        return pages.hashCode();
    }
}
