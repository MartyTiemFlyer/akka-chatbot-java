package wr.threads;

import wr.resources.IBuffer;

public class Agent implements Runnable {
    private IBuffer b; // ссылка на общий буфер

    public Agent(IBuffer b) { // Конструктор
        super();
        this.b = b;
    }

    @Override
    public void run() {
        int number = (int) (Math.random() * 10) + 1;
        System.out.println("Число: " + number);
        while (true) {
            if (Thread.currentThread().isInterrupted()) { break; }

            if (number <= 6) { b.readElem();}
            else { b.addElem();}

            try { Thread.sleep(10);}
            catch (InterruptedException e) {break;}
        }

        if (number <= 6) { System.out.println("Писатель А остановлен...");}
        else { System.out.println("Читатель А остановлен...");}
    }

}
