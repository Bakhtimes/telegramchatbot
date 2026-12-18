package com.kmeditech.telegramchatbot.client;

import java.util.Base64;
import java.util.List;

import org.springframework.core.io.ByteArrayResource;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.content.Media;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;

import com.kmeditech.telegramchatbot.utils.DocumentImageEncoder;

@Service
@Primary
public class AIVisionService {

    private final ChatClient chatClient;

    public AIVisionService(ChatClient chatClient) {
	this.chatClient = chatClient;
    }

    public String analyzeBytes(String chatId, String prompt, byte[] fileBytes, MimeType mimeType) {
	if (!isSupportedMimeType(mimeType))
	    throw new IllegalArgumentException();

	String scopedSessionId = buildSessionId(chatId);
	List<String> base64Images = DocumentImageEncoder.encodeToBase64Images(fileBytes, mimeType);

	Media[] mediaArray = base64Images.stream()
		.map(base64 -> new Media(mimeType, new ByteArrayResource(Base64.getDecoder().decode(base64))))
		.toArray(Media[]::new);

	ChatResponse response = chatClient.prompt()
		.user(u -> u
			.text(prompt)
			.media(mediaArray))
		.advisors(SessionAdvisors.session(scopedSessionId))
		.call()
		.chatResponse();

	if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
	    return "";
	}

	String content = response.getResult().getOutput().getText();
	if (content == null)
	    return "";

	return content;
    }

    public static boolean isSupportedMimeType(MimeType mimeType) {
	String mimeString = mimeType.toString();
	return mimeType.getType().equals("image") || mimeString.equals("application/pdf");
    }

    private String buildSessionId(String chatId) {
	if (chatId == null || chatId.isBlank()) {
	    throw new IllegalArgumentException("userId cannot be null or blank");
	}
	return "BotUser: " + chatId;
    }
}
