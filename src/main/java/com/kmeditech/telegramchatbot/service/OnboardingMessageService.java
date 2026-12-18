package com.kmeditech.telegramchatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.kmeditech.telegramchatbot.client.AIVisionService;
import com.kmeditech.telegramchatbot.client.MessageClient;
import com.kmeditech.telegramchatbot.dto.FileMetadata;
import com.kmeditech.telegramchatbot.dto.Message;
import com.kmeditech.telegramchatbot.dto.Update;
import com.kmeditech.telegramchatbot.dto.callback.AnswerCallbackQueryRequest;
import com.kmeditech.telegramchatbot.dto.callback.CallbackQuery;
import com.kmeditech.telegramchatbot.entity.BotUser;
import com.kmeditech.telegramchatbot.entity.DataConsentStatus;
import com.kmeditech.telegramchatbot.entity.OnboardingState;
import com.kmeditech.telegramchatbot.entity.SupportedLanguage;
import com.kmeditech.telegramchatbot.repository.BotUserStore;
import com.kmeditech.telegramchatbot.utils.MessageHelper;
import com.kmeditech.telegramchatbot.utils.Utils;

import jakarta.transaction.Transactional;

@Service
public class OnboardingMessageService {

    private static final Logger logger = LoggerFactory.getLogger(OnboardingMessageService.class);

    private final BotUserStore userRepository;
    private final MessageClient messageClient;
    private final AIVisionService aiService;

    public OnboardingMessageService(BotUserStore userRepository, MessageClient messageClient,
	    AIVisionService aiService) {
	this.userRepository = userRepository;
	this.messageClient = messageClient;
	this.aiService = aiService;
    }

    @Transactional
    public void handleUpdate(long chatId, Update update) {
	if (update.isCommand("/start")) {
	    BotUser user = userRepository.findById(chatId)
		    .orElseGet(() -> new BotUser(chatId, OnboardingState.AWAITING_LANGUAGE));

	    SupportedLanguage language = getLanguageFromUserOrUpdate(user, update);
	    user.setState(OnboardingState.AWAITING_LANGUAGE);
	    user.setLanguage(language);
	    userRepository.save(user);
	    sendText(chatId, MessageHelper.get(language, "welcome"));
	    sendLanguageOptions(chatId, language);
	    return;
	}

	userRepository.findById(chatId).ifPresentOrElse(user -> handleRegisteredUser(chatId, user, update),
		() -> handleUninitializedUser(chatId, update));
    }

    private void handleUninitializedUser(long chatId, Update update) {
	SupportedLanguage language = SupportedLanguage.extractCodeFromUpdate(update);
	if (update.hasCallbackQuery()) {
	    answerCallbackQuery(update.callbackQuery().id(), MessageHelper.get(language, "select-language"));
	}

	sendText(chatId, MessageHelper.get(language, "uninitialized-message-response"));
    }

    private void handleRegisteredUser(long chatId, BotUser user, Update update) {
	SupportedLanguage extractedLanguage = getLanguageFromUserOrUpdate(user, update);
	switch (user.getState()) {
	case AWAITING_LANGUAGE -> {
	    if (!update.hasCallbackQuery()) {
		sendLanguageOptions(chatId, extractedLanguage);
		return;
	    }

	    CallbackQuery query = update.callbackQuery();
	    answerCallbackQuery(query.id(), "");

	    try {
		SupportedLanguage languageValue = SupportedLanguage.valueOf(query.data());
		user.setLanguage(languageValue);
		user.setState(OnboardingState.AWAITING_NAME);
		sendText(chatId, MessageHelper.get(languageValue, "name-prompt"));
	    } catch (IllegalArgumentException e) {
		sendText(chatId, MessageHelper.get(extractedLanguage, "invalid-language-response"));
	    }
	}
	case AWAITING_NAME -> {
	    if (update.hasCallbackQuery()) {
		answerCallbackQuery(update.callbackQuery().id(),
			MessageHelper.get(extractedLanguage, "name-callback-query-response"));
		return;
	    }

	    Message message = update.message();
	    if (!message.hasText() || message.text().isBlank()) {
		sendText(chatId, MessageHelper.get(extractedLanguage, "invalid-name-response"));
		return;
	    }

	    user.setName(message.text().trim());
	    user.setState(OnboardingState.AWAITING_PHONE_NUMBER);
	    sendText(chatId, MessageHelper.get(extractedLanguage, "name-complete-message", user.getName()));
	    messageClient.sendMessage(new Message(chatId, MessageHelper.get(extractedLanguage, "phone-prompt")),
		    Utils.createContactKeyboard(MessageHelper.get(extractedLanguage, "phone-contact-button")));
	}
	case AWAITING_PHONE_NUMBER -> {
	    if (update.hasCallbackQuery()) {
		answerCallbackQuery(update.callbackQuery().id(),
			MessageHelper.get(extractedLanguage, "phone-callback-query-response"));
		return;
	    }

	    Message message = update.message();
	    if (!message.hasContact()) {
		messageClient.sendMessage(
			new Message(chatId, MessageHelper.get(extractedLanguage, "phone-plain-text-response")),
			Utils.createContactKeyboard(MessageHelper.get(extractedLanguage, "phone-contact-button")));
		return;
	    }

	    user.setPhoneNumber(message.contact().phoneNumber());
	    user.setState(OnboardingState.AWAITING_DATA_CONSENT);
	    logger.info(MessageHelper.get(extractedLanguage, "data-consent-prompt"));
	    messageClient.sendMessage(new Message(chatId, MessageHelper.get(extractedLanguage, "data-consent-prompt")),
		    Utils.createDataConsentOptionsKeyboard(extractedLanguage));
	}
	case AWAITING_DATA_CONSENT -> {
	    if (!update.hasCallbackQuery()) {
		messageClient.sendMessage(
			new Message(chatId, MessageHelper.get(extractedLanguage, "data-consent-prompt")),
			Utils.createDataConsentOptionsKeyboard(extractedLanguage));
		return;
	    }

	    CallbackQuery query = update.callbackQuery();
	    answerCallbackQuery(query.id(), "");

	    try {
		DataConsentStatus status = DataConsentStatus.valueOf(query.data());
		user.setConsentStatus(status);
		user.setState(OnboardingState.AWAITING_DATA);
		sendText(chatId, MessageHelper.get(extractedLanguage, "file-prompt"));
	    } catch (IllegalArgumentException e) {
		sendText(chatId, MessageHelper.get(extractedLanguage, "invalid-data-consent-response"));
	    }
	}
	case AWAITING_DATA -> {
	    if (update.hasCallbackQuery()) {
		answerCallbackQuery(update.callbackQuery().id(),
			MessageHelper.get(extractedLanguage, "invalid-file-response"));
		return;
	    }

	    if (!update.hasMessage() || !update.message().hasFile()) {
		sendText(chatId, MessageHelper.get(extractedLanguage, "invalid-file-response"));
		return;
	    }

	    Message message = update.message();
	    FileMetadata metadata = message.extractFileMetadata();
	    logger.info(metadata.toString());

	    if (!messageClient.isMetadataValid(metadata)) {
		sendText(chatId, MessageHelper.get(extractedLanguage, "large-file-response"));
		return;
	    }

	    try {
		byte[] fileBytes = messageClient.downloadFile(metadata.fileId());

		sendText(chatId, "File received (%s). Your setup is complete!".formatted(metadata.fileName()));
		sendText(chatId, "File size: %s".formatted(fileBytes.length));
		sendText(chatId, "Mime type: %s".formatted(metadata.mimeType()));
		String response = aiService.analyzeBytes(
			String.valueOf(chatId), 
			MessageHelper.get(extractedLanguage, "inbody-ai-prompt"), 
			fileBytes,
			metadata.mimeType());
		sendText(chatId, response);
	    } catch (Exception e) {
		e.printStackTrace();
		sendText(chatId, MessageHelper.get(extractedLanguage, "file-download-failure-response"));
	    }
	}
	}
    }

    private SupportedLanguage getLanguageFromUserOrUpdate(BotUser user, Update update) {
	if (user.getLanguage() != null) {
	    return user.getLanguage();
	} else {
	    return SupportedLanguage.extractCodeFromUpdate(update);
	}
    }

    private void answerCallbackQuery(String queryId, String text) {
	messageClient.answerCallbackQuery(new AnswerCallbackQueryRequest(queryId, text, false));
    }

    private void sendText(long chatId, String text) {
	Message reply = new Message(chatId, text);
	logger.info(chatId + ":" + text);
	messageClient.sendMessage(reply);
    }

    private void sendLanguageOptions(long chatId, SupportedLanguage language) {
	messageClient.sendMessage(new Message(chatId, MessageHelper.get(language, "select-language")),
		Utils.createLanguageOptionsKeyboard());
	logger.info(MessageHelper.get(language, "select-language"));
    }
}
