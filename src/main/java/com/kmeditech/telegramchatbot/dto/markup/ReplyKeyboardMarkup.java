package com.kmeditech.telegramchatbot.dto.markup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReplyKeyboardMarkup(
	List<List<KeyboardButton>> keyboard,
	@JsonProperty("resize_keyboard") boolean resizeKeyboard,
	@JsonProperty("one_time_keyboard") boolean oneTimeKeyboard) implements ReplyMarkup {
}
