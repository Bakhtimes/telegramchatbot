package com.kmeditech.telegramchatbot.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kmeditech.telegramchatbot.dto.Update;
import com.kmeditech.telegramchatbot.service.OnboardingMessageService;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/telegram")
public class TelegramController {

    private final OnboardingMessageService messageService;

    public TelegramController(OnboardingMessageService messageService) {
	this.messageService = messageService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> onUpdate(@RequestBody Update update) {
	try {
	    Optional<Long> optId = update.extractChatId();
	    if (optId.isEmpty())
		return ResponseEntity.badRequest().build();

	    messageService.handleUpdate(optId.get(), update);
	    return ResponseEntity.ok().build();
	} catch (Exception e) {
	    return ResponseEntity.internalServerError().build();
	}
    }

}
