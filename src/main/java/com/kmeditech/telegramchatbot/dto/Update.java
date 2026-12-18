package com.kmeditech.telegramchatbot.dto;

import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kmeditech.telegramchatbot.dto.callback.CallbackQuery;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Update(
	@JsonProperty("update_id") long updateId,

	Message message,

	@JsonProperty("callback_query") CallbackQuery callbackQuery) {
    public boolean hasCallbackQuery() {
	return callbackQuery != null;
    }

    public boolean hasMessage() {
	return message != null;
    }

    public Optional<Long> extractChatId() {
	if (hasMessage() && message.hasChat()) {
	    return Optional.of(message.chat().id());
	}
	if (hasCallbackQuery() && callbackQuery.hasMessage() && callbackQuery.message().hasChat()) {
	    return Optional.of(callbackQuery.message().chat().id());
	}
	return Optional.empty();
    }

    public boolean isCommand(String command) {
	return hasMessage() && message.hasText() && command.equalsIgnoreCase(message.text().trim());
    }
}