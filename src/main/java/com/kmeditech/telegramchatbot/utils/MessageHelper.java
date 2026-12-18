package com.kmeditech.telegramchatbot.utils;

import java.text.MessageFormat;
import java.util.ResourceBundle;

import com.kmeditech.telegramchatbot.entity.SupportedLanguage;

public class MessageHelper {
    private static final String BUNDLE_BASE_NAME = "messages.messages";

    public static String get(SupportedLanguage language, String key, Object... args) {
	ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, language.getLocale());
	String pattern = bundle.getString(key);

	if (args.length > 0) {
	    return MessageFormat.format(pattern, args);
	} else {
	    return pattern;
	}
    }
}
