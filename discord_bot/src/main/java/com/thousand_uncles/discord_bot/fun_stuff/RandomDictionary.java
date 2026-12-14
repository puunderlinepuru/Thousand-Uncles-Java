package com.thousand_uncles.discord_bot.fun_stuff;

import com.thousand_uncles.discord_bot.util.YAMLHandler;
import com.thousand_uncles.discord_bot.config.GlobalConfigThings;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class RandomDictionary {

    private static GlobalConfigThings globalConfigThings;

    RandomDictionary(GlobalConfigThings globalConfigThings){
        RandomDictionary.globalConfigThings = globalConfigThings;
    }

    @SuppressWarnings("unchecked")
    public static Optional<String> getWisdom(){
        List<String> dictionary = (List<String>) YAMLHandler.yamlRead("resources/dictionary.yml").get("words");
        int n = globalConfigThings.getRand().nextInt(dictionary.size());
        if (n == 5){
            return Optional.empty();
        }
        String rolled = dictionary.get(n);
        return rolled.describeConstable();
    }
}
