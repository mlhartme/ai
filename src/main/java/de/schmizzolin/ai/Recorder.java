package de.schmizzolin.ai;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.io.ByteArrayOutputStream;

public class Recorder {
    private static final int SAMPLE_RATE = 16_000;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private TargetDataLine line;
    private ByteArrayOutputStream audio;
    private Thread captureThread;

    public Recorder() throws Exception {
        line = (TargetDataLine) AudioSystem.getLine(new DataLine.Info(TargetDataLine.class, FORMAT));
        audio = new ByteArrayOutputStream();
        captureThread = new Thread(() -> capture(line, audio), "audio-capture");
    }

    public void start() throws Exception {
        line.open(FORMAT);
        line.start();
        captureThread = new Thread(() -> capture(line, audio), "audio-capture");
        captureThread.start();
    }

    public float[] stop() throws InterruptedException {
        line.stop();
        line.close();
        captureThread.join();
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
