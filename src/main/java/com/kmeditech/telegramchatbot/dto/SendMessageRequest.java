package com.kmeditech.telegramchatbot.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kmeditech.telegramchatbot.dto.markup.ReplyMarkup;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SendMessageRequest(
	@JsonProperty("chat_id") Long chatId,
	String text,
	@JsonProperty("reply_markup") ReplyMarkup replyMarkup) {
}