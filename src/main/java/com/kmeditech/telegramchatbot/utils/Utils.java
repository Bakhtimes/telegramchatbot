package com.kmeditech.telegramchatbot.utils;

import java.util.List;

import com.kmeditech.telegramchatbot.dto.markup.InlineKeyboardButton;
import com.kmeditech.telegramchatbot.dto.markup.InlineKeyboardMarkup;
import com.kmeditech.telegramchatbot.dto.markup.KeyboardButton;
import com.kmeditech.telegramchatbot.dto.markup.ReplyKeyboardMarkup;
import com.kmeditech.telegramchatbot.entity.DataConsentStatus;
import com.kmeditech.telegramchatbot.entity.SupportedLanguage;

public class Utils {
    public static ReplyKeyboardMarkup createContactKeyboard(String buttonText) {
	KeyboardButton contactButton = new KeyboardButton(buttonText, true);

	return new ReplyKeyboardMarkup(
		List.of(List.of(contactButton)),
		true,
		true);
    }

    public static InlineKeyboardMarkup createLanguageOptionsKeyboard() {
	List<InlineKeyboardButton> options = List.of(
		new InlineKeyboardButton("Қазақ", SupportedLanguage.KAZAKH.toString()),
		new InlineKeyboardButton("Русский", SupportedLanguage.RUSSIAN.toString()),
		new InlineKeyboardButton("English", SupportedLanguage.ENGLISH.toString()));
	return new InlineKeyboardMarkup(List.of(options));
    }

    public static InlineKeyboardMarkup createDataConsentOptionsKeyboard(SupportedLanguage language) {
	List<List<InlineKeyboardButton>> options = List.of(
		List.of(new InlineKeyboardButton(MessageHelper.get(language, "data-consent-granted-status"), DataConsentStatus.GRANTED.toString())),
		List.of(new InlineKeyboardButton(MessageHelper.get(language, "data-consent-denied-status"), DataConsentStatus.DENIED.toString())));
	return new InlineKeyboardMarkup(options);
    }
}
