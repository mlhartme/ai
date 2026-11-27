package de.schmizzolin.ai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.io.IOException;

public class Chatty {
    private static final String DEFAULT_OPENAI_MODEL = "gpt-6.2-sol";
    private static final String DEFAULT_GEMINI_MODEL = "gemini-2.5-flash";
    private static final String DEFAULT_OLLAMA_MODEL = "llama3.2";
    private static final String DEFAULT_OLLAMA_URL = "http://localhost:11434";

    String ask(String question) throws IOException {
        return createModel().chat(question);
    }

    private static ChatModel createModel() throws IOException {
        return OllamaChatModel.builder()
                .baseUrl(setting("OLLAMA_BASE_URL", DEFAULT_OLLAMA_URL))
                .modelName(setting("OLLAMA_MODEL", DEFAULT_OLLAMA_MODEL))
                .build();
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
