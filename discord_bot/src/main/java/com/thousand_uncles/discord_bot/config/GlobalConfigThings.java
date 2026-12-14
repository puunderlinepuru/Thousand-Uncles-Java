package com.thousand_uncles.discord_bot.config;

import com.thousand_uncles.data.util.YAMLHandler;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.object.entity.Guild;
import discord4j.core.object.entity.channel.MessageChannel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Configuration
public class GlobalConfigThings {

    private static Random rand;
    private final MessageChannel theCave;
    private final MessageChannel currentlyGaming;
    private boolean appLocked = false;
    private int pets = 0;


    GlobalConfigThings(GatewayDiscordClient client, BotConfig botConfig){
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

    @Bean
    public ObjectMapper ObjectMapper(){
        return new ObjectMapper();
    }

    @Bean
    @SuppressWarnings("unchecked")
    public List<String> mapNames(){
        return (List<String>) YAMLHandler.yamlRead("resources/maps.yaml").get("maps");
    }
    @Bean
    @SuppressWarnings("unchecked")
    public Map<String, String> mapSuffixes(){
        return (Map<String, String>) YAMLHandler.yamlRead("resources/maps.yaml").get("map_suffixes");
    }

    @Bean
    public Random getRand(){
        return rand;
    }

    @Bean
    public MessageChannel getTheCave(){
        return theCave;
    }

    @Bean
    public MessageChannel getCurrentlyGaming(){
        return currentlyGaming;
    }

    public int getPets() {
        return pets;
    }

    public void setPets(int pets) {
        this.pets = pets;
    }

    public void setAppLocked(boolean isIt) {
        appLocked = isIt;
    }

    public boolean isAppLocked() {
        return appLocked;
    }
}
