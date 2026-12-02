package com.thousand_uncles.discord_bot.common.util;

import tools.jackson.databind.ObjectMapper;
import com.thousand_uncles.discord_bot.config.BotConfig;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.object.entity.Guild;
import discord4j.core.object.entity.channel.MessageChannel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Random;

//TODO REMOVE.  There's Autowired GlobalThings, DOn't need this one.
@Component
public class GlobalThings {
    private static Random rand;
    private static boolean appLocked = false;
    private static int pets = 0;
    private static MessageChannel theCave;
    private static MessageChannel currentlyGaming;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    GatewayDiscordClient client;
    BotConfig botConfig;

    GlobalThings(GatewayDiscordClient client, BotConfig botConfig){
        this.client = client;
        this.botConfig = botConfig;


        System.out.println("Generating random sequence seed...");
        rand = new Random();

        final String SERVER_ID = botConfig.getServer_id();
        final String THE_CAVE_CHANNEL_ID = botConfig.getThe_cave_channel_id();
        final String CURRENTLY_GAMING_CHANNEL_ID = botConfig.getCurrently_gaming_channel_id();

        Guild server = client.getGuildById(Snowflake.of(SERVER_ID)).block();
        assert server != null;
        theCave = (MessageChannel) server.getChannelById(Snowflake.of(THE_CAVE_CHANNEL_ID)).block();
        currentlyGaming = (MessageChannel) server.getChannelById(Snowflake.of(CURRENTLY_GAMING_CHANNEL_ID)).block();
    }

    public static Random getRand() {return rand;}

    public static boolean isAppLocked() {
        return appLocked;
    }

    public static void setAppLocked(boolean isAppLocked) {
        GlobalThings.appLocked = isAppLocked;
    }

    public static void setPets(int pets) {
        GlobalThings.pets = pets;
    }

    public static int getPets() {
        return pets;
    }

    public static MessageChannel getTheCave() {
        return theCave;
    }

    public static MessageChannel getCurrentlyGaming() {
        return currentlyGaming;
    }
}
