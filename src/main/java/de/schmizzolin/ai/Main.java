package de.schmizzolin.ai;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Press return to start recording.");
        System.in.read();

        Recorder recorder = new Recorder();
        recorder.start();
        System.out.println("Now recording ... press enter to stop.");
        float[] audio;
        try {
            System.in.read();
        } finally {
            audio = recorder.stop();
        }

        String transcript = Wisper.create().transcribe(audio);
        String response = new OpenAiResponder().respond(transcript);
        System.out.println(response);
    }
}
