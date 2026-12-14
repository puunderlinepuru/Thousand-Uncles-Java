package com.thousand_uncles.discord_bot.fun_stuff;

import com.thousand_uncles.discord_bot.config.GlobalConfigThings;
import org.springframework.stereotype.Component;

@Component
public class RandomNumberInRange {

    private static GlobalConfigThings globalConfigThings;

    RandomNumberInRange(GlobalConfigThings globalConfigThings){
        RandomNumberInRange.globalConfigThings = globalConfigThings;
    }

    public static Integer getNumber(int firstNumber, int secondNumber){
        int n = globalConfigThings.getRand().nextInt(secondNumber + 1 - firstNumber) + firstNumber;
        System.out.println("from" + firstNumber + " to " + secondNumber + " rolled " + n);
        return n;
    }
}
