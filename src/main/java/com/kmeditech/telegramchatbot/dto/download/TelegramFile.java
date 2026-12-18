package com.kmeditech.telegramchatbot.dto.download;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TelegramFile(
	@JsonProperty("file_id") String fileId,
	@JsonProperty("file_unique_id") String fileUniqueId,
	@JsonProperty("file_size") Long fileSize,
	@JsonProperty("file_path") String filePath) {
}
