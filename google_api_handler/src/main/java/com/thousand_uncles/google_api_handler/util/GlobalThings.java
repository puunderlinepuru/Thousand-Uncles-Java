package com.thousand_uncles.google_api_handler.util;

import com.thousand_uncles.data.util.YAMLHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GlobalThings {
//    TODO Move to Configuration GlobalConfigThings as well
    public enum GameServerCommand {
        PrintToChatAll,
        PrintCenterTextAll
    }

    private static final List<String> mapIDS = (List<String>) YAMLHandler.yamlRead("shared_resources/maps.yaml").get("maps");

    public static List<String> getMapIDS() {return mapIDS;}

    public static Integer getMapID(String mapName) {return mapIDS.indexOf(mapName);}
}
