package de.schmizzolin.ai;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.io.ByteArrayOutputStream;

final class AudioRecorder {
    private static final int SAMPLE_RATE = 16_000;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    float[] record() throws Exception {
        TargetDataLine line = (TargetDataLine) AudioSystem.getLine(new DataLine.Info(TargetDataLine.class, FORMAT));
        line.open(FORMAT);
        line.start();

        ByteArrayOutputStream audio = new ByteArrayOutputStream();
        Thread capture = new Thread(() -> capture(line, audio), "audio-capture");
        capture.start();

        System.out.println("Now recording ... press enter to stop.");
        try {
            System.in.read();
        } finally {
            line.stop();
            line.close();
        }
        capture.join();

        return toFloatSamples(audio.toByteArray());
    }

    private static void capture(TargetDataLine line, ByteArrayOutputStream audio) {
        byte[] buffer = new byte[4096];
        int count;
        while ((count = line.read(buffer, 0, buffer.length)) > 0) {
            audio.write(buffer, 0, count);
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
}
