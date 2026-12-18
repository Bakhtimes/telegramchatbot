package com.kmeditech.telegramchatbot.client;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.kmeditech.telegramchatbot.dto.FileMetadata;
import com.kmeditech.telegramchatbot.dto.Message;
import com.kmeditech.telegramchatbot.dto.callback.AnswerCallbackQueryRequest;
import com.kmeditech.telegramchatbot.dto.markup.ReplyMarkup;

@Service
@Profile("dev")
public class MockTelegramClient implements MessageClient {

    private final Resource resource;

    public MockTelegramClient(@Value("classpath:files/example.jpg") Resource resource) {
	this.resource = resource;
    }

    @Override
    public void sendMessage(Message message) {
    }

    @Override
    public void sendMessage(Message message, ReplyMarkup markup) {
    }

    @Override
    public void answerCallbackQuery(AnswerCallbackQueryRequest request) {
    }

    @Override
    public byte[] downloadFile(String fileId) {
	if (!fileId.equals("0"))
	    return null;

	try {
	    return resource.getContentAsByteArray();
	} catch (IOException e) {
	    e.printStackTrace();
	}

	return null;
    }

    @Override
    public boolean isMetadataValid(FileMetadata metadata) {
	return true;
    }
}
