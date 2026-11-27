package de.schmizzolin.ai;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class WhisperModel {
    private static final String MODEL_NAME = "ggml-base.bin";
    private static final String MODEL_URL =
            "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/" + MODEL_NAME;

    private WhisperModel() {
    }

    static Path path() throws IOException {
        String configuredPath = System.getenv("WHISPER_MODEL_PATH");
        if (configuredPath != null && !configuredPath.isBlank()) {
            Path model = Path.of(configuredPath);
            if (Files.isRegularFile(model)) {
                return model;
            }
            throw new IOException("Whisper model not found: " + model);
        }

        Path model = Path.of(System.getProperty("user.home"), ".cache", "whisper", MODEL_NAME);
        if (Files.isRegularFile(model)) {
            return model;
        }

        download(model);
        return model;
    }

    private static void download(Path model) throws IOException {
        Files.createDirectories(model.getParent());
        Path temporaryFile = Files.createTempFile(model.getParent(), "whisper-model-", ".download");
        try {
            System.out.println("Downloading Whisper model (one time) ...");
            var connection = new URL(MODEL_URL).openConnection();
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(60_000);
            try (var input = connection.getInputStream()) {
                Files.copy(input, temporaryFile, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temporaryFile, model, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
