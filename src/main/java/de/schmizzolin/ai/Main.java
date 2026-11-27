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

        String question = Wisper.create().transcribe(audio);
        System.out.println("question: " + question);
        String answer = new Chatty().ask(question);
        System.out.println(answer);
    }
}
