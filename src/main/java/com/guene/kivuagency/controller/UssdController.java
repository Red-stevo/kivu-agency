package com.guene.kivuagency.controller;


import com.guene.kivuagency.service.UssdService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ussd")
public class UssdController {

    private final UssdService ussdService;

    @PostMapping(value = "/callback", produces = "text/plain")
    public String handleUssd(
            @RequestParam String sessionId,
            @RequestParam String phoneNumber,
            @RequestParam String text) {
        return ussdService.processUssdRequest(sessionId, phoneNumber, text);
    }
}
