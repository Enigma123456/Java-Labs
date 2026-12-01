package lab9.buffer;

public class ProducerConsumerDemo {

    private static final int BUFFER_CAPACITY = 10;
    private static final int PRODUCERS_COUNT = 5;
    private static final int TRANSLATORS_COUNT = 2;
    private static final int MESSAGES_TO_PRINT = 100;

    public static void main(String[] args) throws InterruptedException {
        RingBuffer buffer1 = new RingBuffer(BUFFER_CAPACITY);
        RingBuffer buffer2 = new RingBuffer(BUFFER_CAPACITY);

        // 5 потоків-генераторів (номери 1..5)
        for (int i = 1; i <= PRODUCERS_COUNT; i++) {
            Thread producer = new Thread(new Producer(i, buffer1), "producer-" + i);
            producer.setDaemon(true);   // ВАЖЛИВО: до start()
            producer.start();
        }

        // 2 потоки-перекладачі (номери 6..7)
        for (int i = 1; i <= TRANSLATORS_COUNT; i++) {
            int id = PRODUCERS_COUNT + i;
            Thread translator = new Thread(new Translator(id, buffer1, buffer2), "translator-" + id);
            translator.setDaemon(true);
            translator.start();
        }

        // Основний потік читає і друкує 100 повідомлень з другого буфера
        for (int i = 1; i <= MESSAGES_TO_PRINT; i++) {
            String message = buffer2.take();
            System.out.println(i + ". " + message);
        }

        System.out.println("Готово: основний потік завершується, демони зупиняться автоматично.");
    }
}
