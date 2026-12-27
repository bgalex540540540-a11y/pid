package com.nightmarechess.network;

import com.nightmarechess.NightmareChess;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;

import java.util.UUID;

public final class ModPayloads {
    public record Morph(UUID player, boolean morphed) implements CustomPayload {
        public static final Id<Morph> ID = new Id<>(NightmareChess.id("morph"));
        public static final PacketCodec<RegistryByteBuf, Morph> CODEC = PacketCodec.tuple(
                Uuids.PACKET_CODEC, Morph::player, PacketCodecs.BOOLEAN, Morph::morphed, Morph::new);

        @Override
        public Id<Morph> getId() {
            return ID;
        }
    }

    public record Jumpscare(UUID player) implements CustomPayload {
        public static final Id<Jumpscare> ID = new Id<>(NightmareChess.id("jumpscare"));
        public static final PacketCodec<RegistryByteBuf, Jumpscare> CODEC = PacketCodec.tuple(
                Uuids.PACKET_CODEC, Jumpscare::player, Jumpscare::new);

        @Override
        public Id<Jumpscare> getId() {
            return ID;
        }
    }

    public record Shake(float strength, int ticks) implements CustomPayload {
        public static final Id<Shake> ID = new Id<>(NightmareChess.id("shake"));
        public static final PacketCodec<RegistryByteBuf, Shake> CODEC = PacketCodec.tuple(
                PacketCodecs.FLOAT, Shake::strength, PacketCodecs.INTEGER, Shake::ticks, Shake::new);

        @Override
        public Id<Shake> getId() {
            return ID;
        }
    }

    public static void init() {
        PayloadTypeRegistry.playS2C().register(Morph.ID, Morph.CODEC);
        PayloadTypeRegistry.playS2C().register(Jumpscare.ID, Jumpscare.CODEC);
        PayloadTypeRegistry.playS2C().register(Shake.ID, Shake.CODEC);
    }
}
