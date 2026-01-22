package com.agentdid127.packPusher;

import com.agentdid127.packPusher.http.GithubReleaseApi;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.packet.c2s.common.SyncedClientOptions;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import net.minecraft.server.ServerMetadata;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import java.util.UUID;

public class PackPusher implements ModInitializer {

    @Override
    public void onInitialize() {

        ServerPlayConnectionEvents.JOIN.register(((serverPlayNetworkHandler, packetSender, minecraftServer) -> {
            try {
                GithubReleaseApi.Asset asset = GithubReleaseApi.getLatest();
                assert asset != null;
                String url = asset.getBrowserDownloadUrl();
                ResourcePackSendS2CPacket packet = new ResourcePackSendS2CPacket(UUID.randomUUID(), url, Util.getRemoteFileSha1(url), false, Optional.empty());
                serverPlayNetworkHandler.sendPacket(packet);
            } catch (IOException | NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }

        }));
    }
}
