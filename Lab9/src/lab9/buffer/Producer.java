package lab9.buffer;

public class Producer implements Runnable {

    private final int id;
    private final RingBuffer output;

    public Producer(int id, RingBuffer output) {
        this.id = id;
        this.output = output;
    }

    @Override
    public void run() {
        int counter = 1;
        try {
            while (true) {
                String message = "Потік № " + id + " згенерував повідомлення " + counter++;
                output.put(message);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
