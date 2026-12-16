package wr.task3;

import wr.resources.LSValueBuffer;
import wr.threads.AgentVersion3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MessageCenter {

    private final LSValueBuffer mailboxCenter = new LSValueBuffer(64, -1);
    private final Map<Integer, AgentVersion3> agents = new ConcurrentHashMap<>();

    public LSValueBuffer getMailboxCenter() {
        return mailboxCenter;
    }

    public void register(AgentVersion3 a) {
        agents.put(a.getId(), a);
    }

    public AgentVersion3 agent(int id) {
        return agents.get(id);
    }
}