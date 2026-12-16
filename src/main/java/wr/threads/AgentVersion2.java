package wr.threads;

import wr.resources.IBuffer;

public class AgentVersion2 implements Runnable {
    private final IBuffer forReadbuf; // ссылки на буфер
    private final IBuffer forWritebuf;
    protected int backpack;

    public AgentVersion2(IBuffer buf1, IBuffer buf2) { // Конструктор
        super();
        this.forReadbuf = buf1;
        this.forWritebuf = buf2;
        this.backpack = 0;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            int value = forReadbuf.get();
            if (Thread.currentThread().isInterrupted()) break;

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            forWritebuf.put(value);
        }
        System.out.println(Thread.currentThread().getName() + " остановлен");
    }
}