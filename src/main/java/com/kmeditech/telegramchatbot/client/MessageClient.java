package com.kmeditech.telegramchatbot.client;

import com.kmeditech.telegramchatbot.dto.FileMetadata;
import com.kmeditech.telegramchatbot.dto.Message;
import com.kmeditech.telegramchatbot.dto.callback.AnswerCallbackQueryRequest;
import com.kmeditech.telegramchatbot.dto.markup.ReplyMarkup;

public interface MessageClient {
    public void sendMessage(Message message);

    public void sendMessage(Message message, ReplyMarkup markup);

    public void answerCallbackQuery(AnswerCallbackQueryRequest query);

    public boolean isMetadataValid(FileMetadata metadata);

    public byte[] downloadFile(String fileId);
}
