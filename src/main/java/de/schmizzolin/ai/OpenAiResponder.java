package de.schmizzolin.ai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

final class OpenAiResponder {
    private static final String MODEL = "gpt-6.2-sol";

    String respond(String transcript) throws IOException {
        String apiKey = Files.readString(Path.of("/Users/mhm/.openAiApiKey"));
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Set the OPENAI_API_KEY environment variable to use the OpenAI API.");
        }

        OpenAIClient client = OpenAIOkHttpClient.builder().apiKey(apiKey.trim()).build();
        ResponseCreateParams params = ResponseCreateParams.builder()
                .model(MODEL)
                .instructions("Respond helpfully to the user's message in the same language.")
                .input(transcript)
                .build();
        Response response = client.responses().create(params);

        return response.output().stream()
                .flatMap(item -> item.message().stream())
                .flatMap(message -> message.content().stream())
                .flatMap(content -> content.outputText().stream())
                .map(outputText -> outputText.text())
                .collect(Collectors.joining());
    }
}
