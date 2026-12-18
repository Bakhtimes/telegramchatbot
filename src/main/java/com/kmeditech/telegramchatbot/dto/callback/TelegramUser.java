package com.kmeditech.telegramchatbot.dto.callback;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TelegramUser(
	Long id,

	@JsonProperty("first_name") String firstName,

	@JsonProperty("language_code") String languageCode) {
}