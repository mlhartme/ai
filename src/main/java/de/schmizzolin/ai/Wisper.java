package de.schmizzolin.ai;

import io.github.givimad.whisperjni.WhisperFullParams;
import io.github.givimad.whisperjni.WhisperContext;
import io.github.givimad.whisperjni.WhisperJNI;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

public class Wisper {
    private static final Path LOG_FILE = Path.of("whisper.log");

    private final Path model;

    public static Wisper create() throws IOException {
        return new Wisper(WhisperModel.path());
    }

    Wisper(Path model) {
        this.model = model;
    }

    String transcribe(float[] audio) throws IOException {
        try (PrintWriter log = new PrintWriter(Files.newBufferedWriter(LOG_FILE))) {
            WhisperJNI.LibraryLogger logger = text -> {
                synchronized (log) {
                    log.print(text);
                    log.flush();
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

                int result = whisper.full(context, params, audio, audio.length);
                if (result != 0) {
                    throw new IllegalStateException("Whisper transcription failed (code " + result + ").");
                }

                return transcript(whisper, context);
            } finally {
                context.close();
                WhisperJNI.setLibraryLogger(null);
            }
        }
    }

    private static String transcript(WhisperJNI whisper, WhisperContext context) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < whisper.fullNSegments(context); i++) {
            result.append(whisper.fullGetSegmentText(context, i));
        }
        return result.toString().trim();
    }
}
