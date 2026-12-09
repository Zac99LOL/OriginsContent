package dev.zac99lol.originscontent.client;

import com.codedisaster.steamworks.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;

public class SteamClient {
    private static boolean isSteamRunning = false;
    private static int tickCount = 0;
    private static SteamUser user;
    private static final SteamUserCallback userCallback = new SteamUserCallback() {};
    private static SteamFriends friends;
    private static final SteamFriendsCallback friendsCallback = new SteamFriendsCallback() {};

    public static void initialize() {
        initSteam();
        ClientTickEvents.END_CLIENT_TICK.register(SteamClient::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> SteamAPI.shutdown());
    }

    private static void initSteam() {
        try {
            Path gameDir = FabricLoader.getInstance().getGameDir();
            FileWriter writer = new FileWriter(gameDir.resolve("steam_appid.txt").toFile());
            writer.write("480");
            try {
                SteamLibraryLoader loader = new SteamLibraryLoaderLwjgl3();
                if (!SteamAPI.loadLibraries(loader)) {
                    throw new InstantiationException();
                }
                if (!SteamAPI.init()) {
                    throw new InstantiationException();
                }
                isSteamRunning = true;
            } catch (InstantiationException | SteamException ignored) {
            }
        } catch (IOException ignored) {
        }
    }

    private static void tick(MinecraftClient client) {
        tickCount++;
        if (tickCount % 100 == 0) {
            if (!isSteamRunning) client.execute(SteamClient::initSteam);
            if (user == null) client.execute(() -> user = new SteamUser(userCallback));
            if (friends == null) client.executeTask(() -> friends = new SteamFriends(friendsCallback));
        }
    }

    public static SteamUser getUser() {
        return user;
    }

    public static boolean isFriendsWith(SteamID user) {
        return friends.getFriendRelationship(user) == SteamFriends.FriendRelationship.Friend;
    }
}
