package de.schmizzolin.ai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiResponsesChatModel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Chatty {
    private static final String DEFAULT_OPENAI_MODEL = "gpt-6.2-sol";
    private static final String DEFAULT_GEMINI_MODEL = "gemini-2.5-flash";
    private static final String DEFAULT_OLLAMA_MODEL = "llama3.2";
    private static final String DEFAULT_OLLAMA_URL = "http://localhost:11434";

    String ask(String question) throws IOException {
        return createModel().chat(question);
    }

    private static ChatModel createModel() throws IOException {
        String provider = setting("AI_PROVIDER", "ollama");
        return switch (provider.toLowerCase()) {
            case "openai" -> openAiModel();
            case "gemini" -> geminiModel();
            case "ollama" -> ollamaModel();
            default -> throw new IllegalArgumentException(
                    "Unsupported AI_PROVIDER '" + provider + "'. Use 'openai', 'gemini', or 'ollama'.");
        };
    }

    private static ChatModel openAiModel() throws IOException {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            Path keyFile = Path.of(System.getProperty("user.home"), ".openAiApiKey");
            if (Files.isRegularFile(keyFile)) {
                apiKey = Files.readString(keyFile).trim();
            }
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Set OPENAI_API_KEY or save the API key in ~/.openAiApiKey to use OpenAI.");
        }
        return OpenAiResponsesChatModel.builder()
                .apiKey(apiKey)
                .modelName(setting("OPENAI_MODEL", DEFAULT_OPENAI_MODEL))
                .build();
    }

    private static ChatModel ollamaModel() {
        return OllamaChatModel.builder()
                .baseUrl(setting("OLLAMA_BASE_URL", DEFAULT_OLLAMA_URL))
                .modelName(setting("OLLAMA_MODEL", DEFAULT_OLLAMA_MODEL))
                .build();
    }

    private static ChatModel geminiModel() throws IOException {
        String apiKey = setting("GOOGLE_AI_GEMINI_API_KEY", setting("GEMINI_API_KEY", ""));
        if (apiKey.isBlank()) {
            Path keyFile = Path.of(System.getProperty("user.home"), ".geminiApiKey");
            apiKey = Files.readString(keyFile).trim();
        }
        return GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName(setting("GEMINI_MODEL", DEFAULT_GEMINI_MODEL))
                .build();
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
