package com.thousand_uncles.discord_bot.services;

import com.thousand_uncles.discord_bot.config.BotConfig;
import com.thousand_uncles.discord_bot.config.GlobalConfigThings;
import com.thousand_uncles.discord_bot.fun_stuff.RandomDictionary;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.object.entity.poll.PollAnswer;
import discord4j.core.object.presence.ClientActivity;
import discord4j.core.object.presence.ClientPresence;
import discord4j.core.object.presence.Status;
import discord4j.core.spec.PollCreateSpec;
import org.springframework.stereotype.Component;

import java.util.List;

@SuppressWarnings("unused")
@Component
public class BotActionsService {
    GatewayDiscordClient client;
    BotConfig botConfig;
    GlobalConfigThings globalConfigThings;

    BotActionsService(GatewayDiscordClient client, BotConfig botConfig, GlobalConfigThings globalConfigThings){
        this.client = client;
        this.botConfig = botConfig;
        this.globalConfigThings = globalConfigThings;
        signalSetup();
        setStatus();
    }


    private void signalSetup(){
        final String READY_MESSAGE = botConfig.getReady_message();

        assert client != null;
        if (READY_MESSAGE != null && !READY_MESSAGE.isEmpty()) {
            globalConfigThings.getTheCave().createMessage().withContent(READY_MESSAGE).block();
        } else {
            globalConfigThings.getTheCave().createMessage().withContent(RandomDictionary.getWisdom().orElse("")).block();
        }
    }

    private void setStatus(){
        assert client != null;

        client.updatePresence(ClientPresence.of(Status.ONLINE, ClientActivity.playing("Creating The Torment Nexus"))).block();
    }

    private void timeoutSkyro(){
        assert client != null;
    }

    public void sendIntoCave(String message){
        globalConfigThings.getTheCave().createMessage(message).block();
    }

    public void sendIntoCurrentlyGaming(String message){
        globalConfigThings.getCurrentlyGaming().createMessage(message).block();
    }

    public void publishCurrentlyGamingPoll(String question, int duration, PollAnswer[] pollAnswers){
        globalConfigThings.getCurrentlyGaming().createPoll(
                PollCreateSpec.builder()
                        .question(question)
                        .addAllAnswers(
                                List.of(pollAnswers)
                        )
                        .duration(duration)
                        .allowMultiselect(false)
                        .build()
        ).block();
    }

    public void publishCavePoll(int duration){
        globalConfigThings.getTheCave().createPoll(
                PollCreateSpec.builder()
                        .question("Test")
                        .addAllAnswers(
                                List.of(
                                        PollAnswer.of("Yes"),
                                        PollAnswer.of("No")
                                )
                        )
                        .duration(duration)
                        .allowMultiselect(false)
                        .build()
        ).block();
    }
}
