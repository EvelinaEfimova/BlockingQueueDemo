package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class BlockingQueueTest {

    @Test
    void constructorRejectsInvalidCapacity() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> new BlockingQueue<>(0));
        assertEquals("capacity must be > 0", ex.getMessage());
    }

    @Test
    void fifoSingleThreadAndSize() throws InterruptedException {
        BlockingQueue<Integer> queue = new BlockingQueue<>(3);
        assertEquals(0, queue.size());

        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);

        assertEquals(3, queue.size());
        assertEquals(1, queue.dequeue());
        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
        assertEquals(0, queue.size());
    }

    @Test
    void producerConsumer() throws InterruptedException {
        BlockingQueue<Integer> queue = new BlockingQueue<>(2);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    queue.enqueue(i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    int val = queue.dequeue();
                    System.out.println("Consumed: " + val);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        assertEquals(0, queue.size());
    }
}
