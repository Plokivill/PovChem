package com.povchem.polytool;

import com.mojang.serialization.Codec;
import com.povchem.chemistry.ElementEnum;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.HashMap;
import java.util.Map;

public record PolytoolData(Map<String, Integer> upgrades) {
    public static final PolytoolData EMPTY = new PolytoolData(Map.of());

    public static final Codec<PolytoolData> CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT)
            .xmap(PolytoolData::new, d -> new HashMap<>(d.upgrades()));

    public static final StreamCodec<ByteBuf, PolytoolData> STREAM_CODEC = ByteBufCodecs.map(
            HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT
    ).map(PolytoolData::new, d -> new HashMap<>(d.upgrades()));

    public int getLevel(ElementEnum el) {
        return upgrades.getOrDefault(el.symbol, 0);
    }

    public PolytoolData withAdded(ElementEnum el, int add) {
        Map<String, Integer> copy = new HashMap<>(upgrades);
        copy.put(el.symbol, getLevel(el) + add);
        return new PolytoolData(Map.copyOf(copy));
    }
}