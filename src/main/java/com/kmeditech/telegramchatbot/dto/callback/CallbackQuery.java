package com.kmeditech.telegramchatbot.dto.callback;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CallbackQuery(
	String id,
	TelegramUser from,
	CallbackMessage message,
	String data) {
    public boolean hasMessage() {
	return message != null;
    }
}