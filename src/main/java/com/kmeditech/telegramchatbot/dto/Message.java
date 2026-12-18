package com.kmeditech.telegramchatbot.dto;

import java.util.List;

import org.springframework.util.MimeType;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Message(
	@JsonProperty("message_id") long messageId,
	Chat chat,
	String text,
	Contact contact,
	Document document,
	From from,
	List<PhotoSize> photo) {
    public Message(long chatId, String text) {
	this(0, new Chat(chatId), text, null, null, null, null);
    }

    public Message withText(String newText) {
	return new Message(messageId, chat, newText, contact, null, null, null);
    }

    public FileMetadata extractFileMetadata() {
	if (hasDocument()) {
	    return new FileMetadata(
		    document.fileId(),
		    document.getDocumentName(),
		    document.fileSize(),
		    MimeType.valueOf(document.mimeType()));
	}

	PhotoSize largestPhoto = photo.get(photo.size() - 1);
	return new FileMetadata(
		largestPhoto.fileId(),
		"photo_%s.jpg".formatted(largestPhoto.fileUniqueId()),
		largestPhoto.fileSize(),
		MimeType.valueOf("image/jpeg"));
    }

    public boolean hasText() {
	return text != null;
    }

    public boolean hasChat() {
	return chat != null;
    }

    public boolean hasContact() {
	return contact != null;
    }

    public boolean hasDocument() {
	return document != null;
    }

    public boolean hasFrom() {
	return from != null;
    }

    public boolean hasFile() {
	return hasDocument() || (photo != null && !photo.isEmpty());
    }
}
