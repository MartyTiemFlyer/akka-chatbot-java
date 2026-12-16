package wr;

import wr.resources.IBuffer;
import wr.resources.LSValueBuffer;
import wr.task3.MessageCenter;
import wr.task3.Service;
import wr.threads.AgentVersion3;

import java.util.ArrayList;
import java.util.List;
public class AppVersion3 {
    public static void main(String[] args) throws Exception {
        final int numAgents = 2;
        final int perAgent  = 3;

        MessageCenter center = new MessageCenter();

        AgentVersion3[] agents = new AgentVersion3[numAgents];
        for (int i = 0; i < numAgents; i++) {
            agents[i] = new AgentVersion3(i + 1, center.getMailboxCenter(), perAgent);
            center.register(agents[i]);
        }

        Thread service = new Thread(
                new Service(center, numAgents * perAgent), "service");
        service.start();

        // Потоки агентов
        Thread[] threads = new Thread[numAgents];
        for (int i = 0; i < numAgents; i++) {
            threads[i] = new Thread(agents[i], "agent-" + (i + 1));
            threads[i].start();
        }

        for (Thread t : threads) t.join();
        service.join();

        System.out.println("--- Конец ---");
    }
}