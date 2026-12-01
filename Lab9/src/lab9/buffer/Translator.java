package lab9.buffer;

public class Translator implements Runnable {

    private final int id;
    private final RingBuffer input;
    private final RingBuffer output;

    public Translator(int id, RingBuffer input, RingBuffer output) {
        this.id = id;
        this.input = input;
        this.output = output;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String message = input.take();
                String translated = "Потік № " + id + " переклав повідомлення «" + message + "»";
                output.put(translated);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
