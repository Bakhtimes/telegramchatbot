package com.kmeditech.telegramchatbot.dto;

import org.springframework.util.MimeType;

public record FileMetadata(
	String fileId,
	String fileName,
	Long fileSize,
	MimeType mimeType) {
}