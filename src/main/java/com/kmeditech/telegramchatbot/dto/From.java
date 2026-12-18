package com.kmeditech.telegramchatbot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record From(
	@JsonProperty("first_name") String firstName,
	@JsonProperty("language_code") String languageCode) {
}