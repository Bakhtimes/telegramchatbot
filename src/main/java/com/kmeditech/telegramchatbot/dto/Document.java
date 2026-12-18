package com.kmeditech.telegramchatbot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Document(
	@JsonProperty("file_id") String fileId,
	@JsonProperty("file_unique_id") String fileUniqueId,
	@JsonProperty("file_name") String fileName,
	@JsonProperty("mime_type") String mimeType,
	@JsonProperty("file_size") Long fileSize) {
    public boolean hasFileName() {
	return fileName != null;
    }

    public String getDocumentName() {
	if (hasFileName()) {
	    return fileName;
	}

	return "document_%s".formatted(fileUniqueId);
    }
}