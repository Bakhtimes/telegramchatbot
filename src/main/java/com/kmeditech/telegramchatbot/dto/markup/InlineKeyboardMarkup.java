package com.kmeditech.telegramchatbot.dto.markup;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record InlineKeyboardMarkup(
	@JsonProperty("inline_keyboard") List<List<InlineKeyboardButton>> inlineKeyboard) implements ReplyMarkup {
}
