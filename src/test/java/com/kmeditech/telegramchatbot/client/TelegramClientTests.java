package com.kmeditech.telegramchatbot.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;

import com.kmeditech.telegramchatbot.dto.Message;
import com.kmeditech.telegramchatbot.dto.SendMessageError;

@RestClientTest(TelegramClient.class)
@TestPropertySource(properties = {
	"logging.level.org.springframework.test.web.client=DEBUG"
})
public class TelegramClientTests {

    private final TelegramClient client;
    private final MockRestServiceServer mockServer;
    private final String token;

    @Autowired
    public TelegramClientTests(
	    TelegramClient client,
	    MockRestServiceServer mockServer,
	    @Value("${telegram.bot.token}") String token
    ) {
	this.client = client;
	this.mockServer = mockServer;
	this.token = token;
    }

    @Test
    void sendMessage_SendsMessage_WhenApiSucceeds() {
	mockServer.expect(requestTo("https://api.telegram.org/bot%s/sendMessage".formatted(token)))
		.andExpect(method(HttpMethod.POST))
		.andExpect(content().contentType(MediaType.APPLICATION_JSON))
		.andExpect(jsonPath("$.chat_id").value(1L))
		.andExpect(jsonPath("$.text").value("Hello World!"))
		.andRespond(withSuccess());

	Message message = new Message(1, "Hello World!");
	client.sendMessage(message);

	mockServer.verify();
    }

    @Test
    void SendMessage_ThrowsException_WhenApiFails() {
	SendMessageError mockError = new SendMessageError(false, 400, "Bad Request: chat not found");

	mockServer.expect(requestTo("https://api.telegram.org/bot%s/sendMessage".formatted(token)))
		.andExpect(method(HttpMethod.POST))
		.andRespond(
			withBadRequest()
				.contentType(MediaType.APPLICATION_JSON)
				.body(mockError.toJson())
		);

	Message message = new Message(1, "Hello World!");

	assertThrows(HttpClientErrorException.BadRequest.class, () -> {
	    client.sendMessage(message);
	});
    }
}
