package com.kmeditech.telegramchatbot.dto.markup;

import com.fasterxml.jackson.annotation.JsonProperty;

public record KeyboardButton(
	String text,
	@JsonProperty("request_contact") boolean requestContact) {
}
