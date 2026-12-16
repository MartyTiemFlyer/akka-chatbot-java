package wr.Lab_1;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Semaphore;

public class Mailbox {

    private final Queue<Message> queue = new ArrayDeque<>();
    private final Semaphore free; // сколько ещё можно положить
    private final Semaphore full = new Semaphore(0);
    private final Semaphore mutex = new Semaphore(1);// Защищает непосредственно операции с очередью

    public Mailbox(int n) {
        if (n <= 0) {throw new IllegalArgumentException("Вместимость должна быть положительной");}
        free = new Semaphore(n);
    }

    // Добавление сообщения в конец MB
    public void put(Message message) throws InterruptedException {
        free.acquire();

        try {
            mutex.acquire();
        } catch (InterruptedException e) {
            free.release();
            throw e;
        }

        try {
            queue.add(message);
        } finally {
            mutex.release();
        }

        full.release();
    }

    // Получение сообщения из начала MB
    public Message receive() throws InterruptedException {
        full.acquire();

        try {
            mutex.acquire();
        } catch (InterruptedException e) {
            full.release();
            throw e;
        }

        Message message;

        try {
            message = queue.poll();
        } finally {
            mutex.release();
        }

        free.release();

        return message;
    }
}