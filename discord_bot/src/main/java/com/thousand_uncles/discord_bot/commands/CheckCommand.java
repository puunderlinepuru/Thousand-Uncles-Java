package com.thousand_uncles.discord_bot.commands;

import com.thousand_uncles.discord_bot.config.BotConfig;
import com.thousand_uncles.discord_bot.util.AppNotifications;
import com.thousand_uncles.discord_bot.config.GlobalConfigThings;
import com.thousand_uncles.discord_bot.dto.ManualIndexedMapRecordEntry;
import com.thousand_uncles.discord_bot.services.RabbitActionsService;
import com.thousand_uncles.discord_bot.util.DiscordBotResponseFormatter;
import discord4j.common.util.Snowflake;
import discord4j.core.GatewayDiscordClient;
import discord4j.core.event.domain.interaction.ChatInputInteractionEvent;
import discord4j.core.event.domain.interaction.SelectMenuInteractionEvent;
import discord4j.core.object.command.ApplicationCommandInteractionOption;
import discord4j.core.object.command.ApplicationCommandInteractionOptionValue;
import discord4j.core.object.component.ActionRow;
import discord4j.core.object.component.SelectMenu;
import discord4j.core.object.entity.Message;
import discord4j.core.spec.InteractionApplicationCommandCallbackReplyMono;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import java.util.List;

@SuppressWarnings("unused")
@Component
@Profile("prod")
public class CheckCommand implements SlashCommand {

    @SuppressWarnings("unassigned")
    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private GatewayDiscordClient client;

    @Autowired
    RabbitActionsService rabbitActionsService;

    @Autowired
    GlobalConfigThings globalConfigThings;

    @Autowired
    private BotConfig botConfig;

    @Override
    public String getName() {
        return "check";
    }

    @Override
    public Mono<Void> handle(ChatInputInteractionEvent event){

        String partialMapName = event.getOption("map")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElseThrow();

        String category = event.getOption("category")
                .flatMap(ApplicationCommandInteractionOption::getValue)
                .map(ApplicationCommandInteractionOptionValue::asString)
                .orElse("any");

        String mapName = null;
        for (String mapNameFromList : globalConfigThings.mapNames()){
            if (mapNameFromList.contains(partialMapName)){
                mapName = mapNameFromList;
                break;
            }
        }
        if (mapName == null){
            for (String mapNameFromList : globalConfigThings.mapSuffixes().keySet()){
                if (mapNameFromList.contains(partialMapName)){
                    mapName = mapNameFromList;
                    break;
                }
            }
        }
        if (mapName == null){
            return mapNotFound(event);
        }


        ManualIndexedMapRecordEntry foundMap = rabbitActionsService.askForMapRecord(mapName, category);
        if (foundMap == null){
            return mapNotFound(event);
        }

        return singleMapFoundResponse(event, foundMap, category);

//        return event.reply()
//                .withEphemeral(true)
//                .withContent(DiscordBotResponseFormatter.mapRecordToMessageContent(foundMap));
    }

    private Mono<Void> multipleMapsFoundResponse(ChatInputInteractionEvent event, String partialMapName, String category, List<SelectMenu.Option> foundMapOptions){
        InteractionApplicationCommandCallbackReplyMono sendMessage = event
                .reply()
                .withContent("Found candidates for " + partialMapName + " - " + category + "%:")
                .withEphemeral(true)
                .withComponents(ActionRow.of(
                        SelectMenu.of("foundMapSelectMenu", foundMapOptions)
                                .withMaxValues(1)));

        return sendMessage
                .flatMapMany(selectMenuMessageId ->
                        client.on(SelectMenuInteractionEvent.class, interactionEvent ->
                                Mono.justOrEmpty(interactionEvent.getInteraction().getMessage())
                                        .map(Message::getId)
                                        .map(Snowflake::asString)
                                        .filter(selectMenuMessageId.toString()::equals)
                                        .then(interactionEvent.reply(interactionEvent.getValues().toString()))
                        )
                )
                .then();
    }

    private Mono<Void> singleMapFoundResponse(ChatInputInteractionEvent event,
                                              ManualIndexedMapRecordEntry foundMap,
                                              String category){
        AppNotifications.Discord.DISCORD_INTERACTION_INFO("Single Map Found Response Case");
        List<String> availableToCheckCategories = botConfig.getAvailable_categories().getCheck();
        List<SelectMenu.Option> availableCategoriesOptions = new java.util.ArrayList<>(List.of());
        for (int i = 0; i < availableToCheckCategories.size(); i++) {
            availableCategoriesOptions.add(i, SelectMenu.Option.of(availableToCheckCategories.get(i), availableToCheckCategories.get(i)));
        }

        return event.reply()
                .withEphemeral(true)
                .withContent("Record for " +
                        foundMap.getMap_name() +
                        " - " + category + "%" + ":\n" +
                        DiscordBotResponseFormatter.mapRecordToMessageContent(foundMap) + "\n " +
                        "Other categories:")
                .withComponents(ActionRow.of(
                        SelectMenu.of("check-" + foundMap.getMap_name(), availableCategoriesOptions)
                                .withMaxValues(1)));
    }

    private Mono<Void> mapNotFound(ChatInputInteractionEvent event){
        return event.reply()
                .withEphemeral(true)
                .withContent("Beep Boop.. There was an error loading the map, sorry :c");
    }
}
