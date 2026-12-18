package com.kmeditech.telegramchatbot.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.kmeditech.telegramchatbot.dto.FileMetadata;
import com.kmeditech.telegramchatbot.dto.Message;
import com.kmeditech.telegramchatbot.dto.SendMessageRequest;
import com.kmeditech.telegramchatbot.dto.callback.AnswerCallbackQueryRequest;
import com.kmeditech.telegramchatbot.dto.download.FileResponse;
import com.kmeditech.telegramchatbot.dto.markup.ReplyMarkup;

@Service
@Profile("!dev")
public class TelegramClient implements MessageClient {

    private static final Logger logger = LoggerFactory.getLogger(TelegramClient.class);
    private static final long MAX_FILE_SIZE_BYTES = 20L * 1024 * 1024;

    private final RestClient apiClient;

    private final RestClient fileClient;

    public TelegramClient(
	    RestClient.Builder builder,
	    @Value("${telegram.bot.token}") String token) {
	this.apiClient = builder
		.baseUrl("https://api.telegram.org/bot%s".formatted(token))
		.build();

	this.fileClient = builder
		.baseUrl("https://api.telegram.org/file/bot%s".formatted(token))
		.build();
    }

    @Override
    public void sendMessage(Message message) {
	sendMessage(message, null);
    }

    @Override
    public void sendMessage(Message message, ReplyMarkup markup) {
	logger.info("Sending message");
	apiClient.post()
		.uri("/sendMessage")
		.contentType(MediaType.APPLICATION_JSON)
		.body(new SendMessageRequest(message.chat().id(), message.text(), markup))
		.retrieve()
		.toBodilessEntity();
    }

    @Override
    public void answerCallbackQuery(AnswerCallbackQueryRequest request) {
	logger.info("Answering callback query");
	apiClient.post()
		.uri("/answerCallbackQuery")
		.contentType(MediaType.APPLICATION_JSON)
		.body(request)
		.retrieve()
		.toBodilessEntity();
    }

    public boolean isMetadataValid(FileMetadata metadata) {
	return metadata.fileSize() != null && metadata.fileSize() <= MAX_FILE_SIZE_BYTES;
    }

    public byte[] downloadFile(String fileId) {
	FileResponse response = apiClient.get()
		.uri(uriBuilder -> uriBuilder
			.path("/getFile")
			.queryParam("file_id", fileId)
			.build())
		.retrieve()
		.body(FileResponse.class);

	if (response == null || !response.ok() || response.result() == null) {
	    throw new IllegalStateException("Failed to retrieve file metadata for ID: " + fileId);
	}

	String filePath = response.result().filePath();

	return fileClient.get()
		.uri("/%s".formatted(filePath))
		.retrieve()
		.body(byte[].class);
    }
}