package de.schmizzolin.ai;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Press return to start recording.");
        System.in.read();

        float[] audio = new AudioRecorder().record();
        String transcript = new WhisperTranscriber(WhisperModel.path()).transcribe(audio);
        System.out.println(transcript);
    }
}
