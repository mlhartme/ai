package de.schmizzolin.ai;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;

/**
 * @see <a href="https://docs.langchain4j.dev/integrations/language-models/google-ai-gemini/">LangChain4j Gemini</a>
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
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

        byte[] audio = recording.toByteArray();
        try (var input = new javax.sound.sampled.AudioInputStream(
                new ByteArrayInputStream(audio), format, audio.length / format.getFrameSize())) {
            Path output = Path.of("aufnahme.wav");
            AudioSystem.write(input, AudioFileFormat.Type.WAVE, output.toFile());
            System.out.println("Aufnahme gespeichert: " + output.toAbsolutePath());
        }
    }
}
