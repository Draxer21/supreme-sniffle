package com.draxer.draxwaypoints.travel;

import com.draxer.draxwaypoints.DraxWaypoints;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Paquetes de la red de Portales de ruta. */
public final class PortalPayloads {
    private PortalPayloads() {}

    /** Un portal de la red, tal como lo ve el cliente. */
    public record Entry(String name, String dimension, BlockPos pos) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Entry::name,
                ByteBufCodecs.STRING_UTF8, Entry::dimension,
                BlockPos.STREAM_CODEC, Entry::pos,
                Entry::new);
    }

    /** Servidor -> cliente: abre la lista de destinos del portal {@code from}. */
    public record Open(Entry from, List<Entry> portals) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(Identifier.fromNamespaceAndPath(DraxWaypoints.MODID, "portal_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> STREAM_CODEC = StreamCodec.composite(
                Entry.STREAM_CODEC, Open::from,
                Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), Open::portals,
                Open::new);

        @Override
        public Type<Open> type() {
            return TYPE;
        }
    }

    /** Cliente -> servidor: viajar desde el portal {@code from} (en la dimensión del jugador) al destino. */
    public record Travel(BlockPos from, String dimension, BlockPos target) implements CustomPacketPayload {
        public static final Type<Travel> TYPE = new Type<>(Identifier.fromNamespaceAndPath(DraxWaypoints.MODID, "portal_travel"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Travel> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Travel::from,
                ByteBufCodecs.STRING_UTF8, Travel::dimension,
                BlockPos.STREAM_CODEC, Travel::target,
                Travel::new);

        @Override
        public Type<Travel> type() {
            return TYPE;
        }
    }

    /** Cliente -> servidor: cambiar el nombre del portal {@code pos} (en la dimensión del jugador). */
    public record Rename(BlockPos pos, String name) implements CustomPacketPayload {
        public static final Type<Rename> TYPE = new Type<>(Identifier.fromNamespaceAndPath(DraxWaypoints.MODID, "portal_rename"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Rename> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Rename::pos,
                ByteBufCodecs.STRING_UTF8, Rename::name,
                Rename::new);

        @Override
        public Type<Rename> type() {
            return TYPE;
        }
    }
}
