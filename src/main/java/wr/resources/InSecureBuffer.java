package wr.resources;

public class InSecureBuffer {
    protected final int[] li;
    protected final int n;
    protected int head = 0;   // откуда читаем (FIFO)
    protected int tail = 0;   // куда пишем
    protected int count = 0;  // сколько занято

    public InSecureBuffer(int n) {
        this.n = n;
        this.li = new int[n];
    }
}

