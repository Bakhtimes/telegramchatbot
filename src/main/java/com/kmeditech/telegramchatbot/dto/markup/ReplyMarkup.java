package com.kmeditech.telegramchatbot.dto.markup;

public sealed interface ReplyMarkup permits
	InlineKeyboardMarkup,
	ReplyKeyboardMarkup {
}