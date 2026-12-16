package wr.task3;

import wr.threads.AgentVersion3;

public class Service implements Runnable {

    private final MessageCenter center;
    private final int totalMessages;

    public Service(MessageCenter center, int totalMessages) {
        this.center = center;
        this.totalMessages = totalMessages;
    }

    @Override
    public void run() {
        for (int i = 0; i < totalMessages; i++) {
            int packed  = center.getMailboxCenter().get();
            int ownerId = packed / 1000;
            int value   = packed % 1000;
            int result  = value + 1;

            AgentVersion3 a = center.agent(ownerId);
            if (a != null) {
                a.getMailboxA().put(result);
                System.out.printf("[Service] v=%d -> agent %d, ответ %d%n", value, ownerId, result);
            }
        }
    }
}