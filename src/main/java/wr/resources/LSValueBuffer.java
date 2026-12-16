package wr.resources;

import wr.resources.IBuffer;
import wr.resources.InSecureBuffer;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.Semaphore;

public class LSValueBuffer extends InSecureBuffer implements IBuffer {

    private final Lock lock = new ReentrantLock();
    private final Semaphore free = new Semaphore(n);
    private final Semaphore full = new Semaphore(0);

    /** Кому принадлежит этот буфер (id агента) */
    private final int ownerId;

    public LSValueBuffer(int n, int ownerId) {
        super(n);
        this.ownerId = ownerId;
    }

    public int getOwnerId() {
        return ownerId;
    }

    // ------------------------------------------------------
    // Перегруженные операции (вызываются под lock)
    protected void add(int k) {
        li[tail] = k;
        //System.out.printf("[Buf owner=%d] записали %d в ячейку %d%n", ownerId, k, tail);
        tail = (tail + 1) % n;
        count++;
    }

    protected void read(int k) {
        //System.out.printf("[Buf owner=%d] считали %d из ячейки %d%n", ownerId, k, head);
        head = (head + 1) % n;
        count--;
    }


    @Override public void addElem() { /* не используется напрямую */ }
    @Override public void readElem() { /* не используется напрямую */ }

    // ------------------------------------------------------
    @Override
    public void put(int k) {
        try {
            free.acquire();               // ждём свободную ячейку
            lock.lock();
            try {
                add(k);
            } finally {
                lock.unlock();
            }
            full.release();               // стало на 1 занято больше
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public int get() {
        int result = -1;
        try {
            full.acquire();               // ждём занятую ячейку
            lock.lock();
            try {
                result = li[head];        // читаем ровно один раз
                read(result);             // read() двигает head
            } finally {
                lock.unlock();
            }
            free.release();               // стало на 1 свободно больше
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return result;
    }
}