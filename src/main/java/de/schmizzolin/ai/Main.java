package de.schmizzolin.ai;

import io.github.givimad.whisperjni.WhisperFullParams;
import io.github.givimad.whisperjni.WhisperJNI;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Press return to start recording.");
        System.in.read();

        AudioFormat format = new AudioFormat(16_000, 16, 1, true, false);
        TargetDataLine line = (TargetDataLine) AudioSystem.getLine(
                new DataLine.Info(TargetDataLine.class, format));
        line.open(format);
        line.start();

        ByteArrayOutputStream recording = new ByteArrayOutputStream();
        Thread capture = new Thread(() -> {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = line.read(buffer, 0, buffer.length)) > 0) {
                recording.write(buffer, 0, count);
            }
        }, "audio-capture");
        capture.start();

        System.out.println("Aufnahme läuft. Zum Beenden Enter drücken.");
        try {
            System.in.read();
        } finally {
            line.stop();
            line.close();
        }
        capture.join();

        float[] samples = toFloatSamples(recording.toByteArray());
        Path model = getModelPath();
        try (PrintWriter whisperLog = new PrintWriter(Files.newBufferedWriter(Path.of("whisper.log")))) {
            WhisperJNI.LibraryLogger logger = text -> {
                synchronized (whisperLog) {
                    whisperLog.print(text);
                    whisperLog.flush();
                }
            };
            WhisperJNI.loadLibrary(logger);
            WhisperJNI.setLibraryLogger(logger);
            WhisperJNI whisper = new WhisperJNI();
            var context = whisper.init(model);
            try {
                WhisperFullParams params = new WhisperFullParams();
                params.language = "de";
                params.printProgress = false;
                params.printTimestamps = false;
                int result = whisper.full(context, params, samples, samples.length);
                if (result != 0) {
                    throw new IllegalStateException("Whisper-Transkription fehlgeschlagen (Code " + result + ").");
                }

                StringBuilder transcript = new StringBuilder();
                for (int i = 0; i < whisper.fullNSegments(context); i++) {
                    transcript.append(whisper.fullGetSegmentText(context, i));
                }
                System.out.println(transcript.toString().trim());
            } finally {
                context.close();
                WhisperJNI.setLibraryLogger(null);
            }
        }
    }

    private static float[] toFloatSamples(byte[] audio) {
        float[] samples = new float[audio.length / 2];
        for (int i = 0; i < samples.length; i++) {
            int low = audio[2 * i] & 0xff;
            int high = audio[2 * i + 1];
            short pcm = (short) ((high << 8) | low);
            samples[i] = pcm / 32768.0f;
        }
        return samples;
    }

    private static Path getModelPath() throws IOException {
        String configuredPath = System.getenv("WHISPER_MODEL_PATH");
        Path model = configuredPath == null || configuredPath.isBlank()
                ? Path.of(System.getProperty("user.home"), ".cache", "whisper", "ggml-base.bin")
                : Path.of(configuredPath);
        if (Files.isRegularFile(model)) {
            return model;
        }
        if (configuredPath != null && !configuredPath.isBlank()) {
            throw new IOException("Whisper-Modell nicht gefunden: " + model);
        }

        Files.createDirectories(model.getParent());
        Path temporaryModel = Files.createTempFile(model.getParent(), "ggml-base-", ".download");
        try {
            System.out.println("Lade Whisper-Modell (einmalig) herunter …");
            URL url = new URL("https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.bin");
            var connection = url.openConnection();
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(60_000);
            try (var input = connection.getInputStream()) {
                Files.copy(input, temporaryModel, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temporaryModel, model, StandardCopyOption.REPLACE_EXISTING);
            return model;
        } finally {
            Files.deleteIfExists(temporaryModel);
        }
    }
}
