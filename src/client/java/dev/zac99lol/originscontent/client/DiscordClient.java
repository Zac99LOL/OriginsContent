package dev.zac99lol.originscontent.client;

import dev.zac99lol.originscontent.OriginsContent;
import net.derfruhling.discord.socialsdk4j.*;
import net.derfruhling.discord.socialsdk4j.callbacks.AuthorizationResult;
import net.derfruhling.discord.socialsdk4j.callbacks.TokenExchangeResult;
import net.derfruhling.discord.socialsdk4j.loader.DirectoryLoader;
import net.derfruhling.discord.socialsdk4j.loader.SocialSdkLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class DiscordClient implements Runnable {
    private static final long APP_ID = 1575117010881482833L;
    private static final String[] SCOPES = new String[]{"openid", "sdk.social_layer", "sdk.social_layer_presence"};
    private final Client client;
    private TokenExchangeResult tokenExchangeResult;

    static DiscordClient initialize() {
        Path extractedDir = FabricLoader.getInstance().getConfigDir().resolve("originscontent").resolve("natives");
        try {
            Files.createDirectories(extractedDir);
        } catch (IOException e) {
        }

        try (var stream = Files.list(FabricLoader.getInstance().getModContainer(OriginsContent.MOD_ID).orElseThrow().getRootPaths().get(0).resolve("discord"))) {
            for (Path file : stream.toList()) {
                if (Files.isRegularFile(file)) {
                    Path target = extractedDir.resolve(file.getFileName().toString());
                    Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        SocialSdkLoader loader = new DirectoryLoader(extractedDir);
        SocialSdk.initialize(loader);

        DiscordClient client = new DiscordClient();
        Thread thread = new Thread(client);
        thread.setName("OriginsContent Discord Thread");
        thread.start();
        return client;
    }

    private DiscordClient() {
        client = new Client();
    }

    public void run() {
        System.out.println("Starting Discord SDK");
        client.setStatusChangedCallback((status, error, errorDetail) -> System.out.println("Discord SDK status changed to: " + status));
        SocialSdk.setLogCallback((logLevel, s) -> System.out.println(s));

        CodeVerifier codeVerifier = client.createAuthorizationCodeVerifier();
        try {
            System.out.println("Starting Discord auth");
            CompletableFuture<AuthorizationResult> a = client.authorize(APP_ID, SCOPES, UUID.randomUUID().toString(), codeVerifier.challenge());
            System.out.println("Getting auth result");
            AuthorizationResult authorizationResult = a.get();
            CompletableFuture<TokenExchangeResult> t = client.getToken(APP_ID,
                authorizationResult.code(),
                codeVerifier.verifier(),
                authorizationResult.redirectUri()
            );
            System.out.println("Getting token");
            tokenExchangeResult = t.get();
            System.out.println("Updating token");
            client.updateToken(tokenExchangeResult.type(), tokenExchangeResult.accessToken()).get();
            System.out.println("Connecting");
            client.connect();
        } catch (InterruptedException e) {
            System.out.println("Thread interrupted while attempting to authenticate with Discord. Discord features will not be available.");
            return;
        } catch (ExecutionException e) {
            System.out.println("Failed to authenticate with Discord. Discord features will not be available.");
            return;
        }

        while (MinecraftClient.getInstance().isRunning()) {
            SocialSdk.runCallbacks();
            MinecraftClient minecraftClient = MinecraftClient.getInstance();

            ActivityBuilder activity = new ActivityBuilder();
            activity.setType(ActivityType.Playing);
            activity.setState("Current screen: " + (minecraftClient.currentScreen != null ? minecraftClient.currentScreen.getTitle().getString() : "null"));
            client.updateRichPresence(activity);

            try {
                Thread.sleep(10);
            } catch (InterruptedException ignored) {
            }
        }
    }

    public @Nullable Client getClient() {
        return client;
    }
}
