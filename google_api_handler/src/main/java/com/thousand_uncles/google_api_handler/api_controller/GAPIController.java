package com.thousand_uncles.google_api_handler.api_controller;

import com.thousand_uncles.google_api_handler.services.AppActionsService;
import com.thousand_uncles.google_api_handler.services.RabbitActionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@SuppressWarnings("unused")
public class GAPIController {

    @Autowired
    RabbitActionsService rabbitActionsService;

    @Autowired
    AppActionsService appActionsService;

    @PostMapping("/test_function")
    public String publishPoll(@RequestBody String message){
        appActionsService.postMessageToServerTrackerAPI(message);
        return "alright";
    }
}
