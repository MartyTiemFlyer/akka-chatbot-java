package wr;

import wr.resources.IBuffer;
import wr.resources.LSValueBuffer;
import wr.threads.AgentVersion2;

import java.util.ArrayList;
import java.util.List;

public class AppVersion2 {
    public static void main(String[] args) {

        IBuffer firstBuffer = new LSValueBuffer(4,2);
        IBuffer secondBuffer = new LSValueBuffer(4,2);
        for (int i = 1; i <= 4; i++) {
            firstBuffer.put(i);
        }

        List<Thread> lt = new ArrayList<>();
        // Создаем AgentV2
        for (int i = 0; i < 2; i++) lt.add(new Thread(new AgentVersion2(firstBuffer, secondBuffer)));


        for (Thread thread : lt) {
            thread.start();
        }
        //Блокируем главный поток
        try {
            Thread.sleep(3000); // блокируем поток на 3000 мс = 3 с
        } catch (InterruptedException e) {}

        for (Thread thread : lt) {
            thread.interrupt();
        }
    }

}
