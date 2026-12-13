package com.povchem.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record RadiationData(long decayStart, long lastUpdate, String dimension) {
    public static final Codec<RadiationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("decay_start").forGetter(RadiationData::decayStart),
            Codec.LONG.fieldOf("last_update").forGetter(RadiationData::lastUpdate),
            Codec.STRING.fieldOf("dimension").forGetter(RadiationData::dimension)
    ).apply(instance, RadiationData::new));

    public static final StreamCodec<ByteBuf, RadiationData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, RadiationData::decayStart,
            ByteBufCodecs.VAR_LONG, RadiationData::lastUpdate,
            ByteBufCodecs.STRING_UTF8, RadiationData::dimension,
            RadiationData::new
    );
}