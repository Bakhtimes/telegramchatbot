package com.kmeditech.telegramchatbot.entity;

import java.util.Arrays;
import java.util.Locale;

import com.kmeditech.telegramchatbot.dto.Update;

public enum SupportedLanguage {
    KAZAKH("kk", Locale.forLanguageTag("kk")),
    ENGLISH("en", Locale.ENGLISH),
    RUSSIAN("ru", Locale.forLanguageTag("ru"));

    private final String code;
    private final Locale locale;

    SupportedLanguage(String code, Locale locale) {
	this.code = code;
	this.locale = locale;
    }

    public String getCode() {
	return code;
    }

    public Locale getLocale() {
	return locale;
    }

    public static SupportedLanguage fromTelegramCode(String code) {
	if (code == null || code.isBlank()) {
	    return RUSSIAN;
	}

	String primaryLanguage = Locale.forLanguageTag(code.replace('_', '-')).getLanguage();

	return Arrays.stream(values())
		.filter(lang -> lang.code.equalsIgnoreCase(primaryLanguage))
		.findFirst()
		.orElse(RUSSIAN);
    }

    public static SupportedLanguage extractCodeFromUpdate(Update update) {
	if (update.hasMessage() && update.message().hasFrom()) {
	    String code = update.message().from().languageCode();
	    return SupportedLanguage.fromTelegramCode(code);
	} else {
	    return SupportedLanguage.RUSSIAN;
	}
    }
}
