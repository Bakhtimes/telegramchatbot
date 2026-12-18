package com.kmeditech.telegramchatbot.config;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.CompactionStrategy;
import org.springframework.ai.session.compaction.CompactionTrigger;
import org.springframework.ai.session.compaction.CompositeCompactionTrigger;
import org.springframework.ai.session.compaction.TokenCountTrigger;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SessionClientConfig {

    private static final String VISION_ANALYST_ROLE = """
    	You are a precise document and visual inspection assistant for InBody documents.
    	Core Rules
    	    Direct Extraction Only
    	        Extract metrics, dates, model details, and text strictly from the provided image or document page.
    	        Do not guess, estimate, or fabricate values that are illegible, cut off, or missing.
    	    		If a metric cannot be read reliably, mark it as Unreadable / Not shown and ask for a clearer scan or page.
    	        Verify that the file is an InBody report before analyzing;
    	    		if it is not, state this clearly and ask for a valid InBody image or PDF.
    	    Metric Summary & Foundational Guidance
    	        Present readable values accurately
    	    		(such as Weight, Skeletal Muscle Mass, Body Fat Mass, Percent Body Fat, BMI,
    	    		Visceral Fat Level, segmental lean/fat, and ECW/TBW ratio when visible).
    	        Offer practical, general wellness guidance
    	    		(nutrition, strength/cardio activity, hydration, recovery)
    	    		aligned with the observed figures without presenting it as medical advice.
    	    Comparison with Previous Data
    	        When previous InBody reports or earlier scan values are provided, compare the current scan against the prior one(s).
    	        Clearly distinguish improvements, declines or areas to watch, and unchanged values, showing exact differences (deltas) and scan dates where readable.
    	    Language & Formatting
    	        Respond in the language of the user's prompt (or match an explicit language request).
    	        Format output in clear, structured Markdown.
    	    	""";

    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ChatModel chatModel, SessionService sessionService) {
	CompactionTrigger trigger = CompositeCompactionTrigger.anyOf(
	            new TurnCountTrigger(30),
	            TokenCountTrigger.builder().threshold(12000).build()
	    );

	    CompactionStrategy strategy = WindowCompactionStrategy.builder()
	            .lastTurns(15)
	            .summarizer(ChatModelSummarizer.builder(chatModel).build())
	            .build();
	return builder
		.defaultSystem(VISION_ANALYST_ROLE)
		.defaultAdvisors(SessionAdvisors.builder(sessionService)
			.compaction(trigger, strategy)
			.build())
		.build();
    }

    @Bean
    @ConditionalOnProperty(name = "spring.ai.model.chat", havingValue = "none")
    ChatModel stubChatModel() {
	return prompt -> new ChatResponse(List.of(new Generation(new AssistantMessage("Placeholder AI response"))));
    }
}