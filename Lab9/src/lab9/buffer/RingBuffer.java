package lab9.buffer;

public class RingBuffer<T> {

    // Один елемент кільця: значення + посилання на наступний вузол
    private static class Node {
        String value;
        Node next;
    }

    private Node head;   // вузол, з якого читаємо
    private Node tail;   // вузол, у який пишемо

    public RingBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        // capacity + 1 вузлів: один завжди залишається вільним
        Node first = new Node();
        Node current = first;
        for (int i = 0; i < capacity; i++) {
            Node node = new Node();
            current.next = node;
            current = node;
        }
        current.next = first;   // замикаємо список у кільце
        head = first;
        tail = first;
    }

    private boolean isEmpty() {
        return head == tail;
    }

    private boolean isFull() {
        return tail.next == head;
    }

    // Додає рядок; якщо буфер повний - чекає, поки з'явиться місце.
    public synchronized void put(String item) throws InterruptedException {
        while (isFull()) {
            wait();
        }
        tail.value = item;
        tail = tail.next;     // збільшуємо "кінцевий індекс"
        notifyAll();          // будимо потоки, що чекають на дані
    }

    // Видобуває рядок; якщо буфер порожній - чекає, поки з'являться дані.
    public synchronized String take() throws InterruptedException {
        while (isEmpty()) {
            wait();
        }
        String item = head.value;
        head.value = null;    // не тримаємо зайве посилання
        head = head.next;     // збільшуємо "головний індекс"
        notifyAll();          // будимо потоки, що чекають на місце
        return item;
    }
}
