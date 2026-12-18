package com.kmeditech.telegramchatbot.dto.callback;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kmeditech.telegramchatbot.dto.Chat;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CallbackMessage(
	@JsonProperty("message_id") Long messageId,
	Chat chat) {
    public boolean hasChat() {
	return chat != null;
    }
}