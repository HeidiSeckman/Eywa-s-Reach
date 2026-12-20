package io.github.heidi.eywasreach;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record IkranFlightPayload(float forward, float strafe, float yaw, float pitch, float vertical) implements CustomPayload {
    public static final CustomPayload.Id<IkranFlightPayload> ID =
        new CustomPayload.Id<>(Identifier.of(EywaSReach.MOD_ID, "ikran_flight"));
    public static final PacketCodec<RegistryByteBuf, IkranFlightPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.FLOAT, IkranFlightPayload::forward,
        PacketCodecs.FLOAT, IkranFlightPayload::strafe,
        PacketCodecs.FLOAT, IkranFlightPayload::yaw,
        PacketCodecs.FLOAT, IkranFlightPayload::pitch,
        PacketCodecs.FLOAT, IkranFlightPayload::vertical,
        IkranFlightPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() { return ID; }
}
