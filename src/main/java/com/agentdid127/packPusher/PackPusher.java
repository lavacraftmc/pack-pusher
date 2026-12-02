package com.agentdid127.packPusher;

import com.agentdid127.packPusher.http.GithubReleaseApi;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PackPusher implements ModInitializer {

    public static final String MOD_ID = "pack-pusher";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private Map<UUID, UUID> playerPacks = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        // Load mod configuration
        ModConfig.load();

        // send packs on join
        ServerPlayConnectionEvents.JOIN.register(((serverPlayNetworkHandler, packetSender, minecraftServer) -> {
            try {
                // get the latest pack
                GithubReleaseApi.Asset asset = GithubReleaseApi.getLatest();
                assert asset != null;
                String url = asset.getBrowserDownloadUrl();

                // generate the pack and send
                UUID uuid = UUID.randomUUID();
                ClientboundResourcePackPushPacket packet = new ClientboundResourcePackPushPacket(uuid, url, Util.getRemoteFileSha1(url), false, Optional.empty());
                serverPlayNetworkHandler.send(packet);

                // store pack for later
                playerPacks.put(serverPlayNetworkHandler.player.getUUID(), uuid);
            } catch (IOException | NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
        }));



        // remove pack on leave
        ServerPlayConnectionEvents.DISCONNECT.register(((serverGamePacketListener, minecraftServer) -> {
            // remove old stored pack
            UUID packUUID = playerPacks.remove(serverGamePacketListener.player.getUUID());

            // remove from player
            ClientboundResourcePackPopPacket packet = new ClientboundResourcePackPopPacket(Optional.of(packUUID));
            serverGamePacketListener.send(packet);
        }));

        LOGGER.info("Pack Pusher Enabled!");
    }


}
