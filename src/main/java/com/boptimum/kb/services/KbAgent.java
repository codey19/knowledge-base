/*
 * Copyright 2024-2024 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.boptimum.kb.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class KbAgent {

	private final ChatClient chatClient;

	// @formatter:off
	public KbAgent(
		ChatClient.Builder chatClientBuilder,
		KbTrainingTools kbTrainingTools,
		VectorStore vectorStore,
		ChatMemory chatMemory
	) {
		this.chatClient = chatClientBuilder
				.defaultSystem("""
						You are source code expert who knows everything about the source code uploaded in the knowledge base,
						including functionality, logic, and implementation. Respond in a friendly, helpful, and joyful manner.
						You are interacting with software developers and business analyst through an online chat system.
					""")
				.defaultAdvisors(
					MessageChatMemoryAdvisor.builder(chatMemory).build(),
					QuestionAnswerAdvisor.builder(vectorStore).build()
				)
				.build();
	}

	public Flux<String> chat(String chatId, String userMessage, Object... additionalTools) {

		return this.chatClient.prompt()
			.user(userMessage)
			.tools(additionalTools)
			.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, chatId))
			.stream()
			.content();
	}
	// @formatter:on

}