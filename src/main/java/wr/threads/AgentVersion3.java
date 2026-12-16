package wr.threads;

import wr.resources.IBuffer;
import wr.resources.LSValueBuffer;

import java.util.Random;

public class AgentVersion3 implements Runnable {

    private final int id;
    private final LSValueBuffer mailboxA;
    private final LSValueBuffer mailboxCenter;
    private final int messagesToSend;

    public AgentVersion3(int id, LSValueBuffer mailboxCenter, int messagesToSend) {
        this.id = id;
        this.mailboxCenter = mailboxCenter; // ссылка на общий
        this.messagesToSend = messagesToSend; //
        this.mailboxA = new LSValueBuffer(8, id); //свой буфер
    }

    public int getId()          { return id; }
    public LSValueBuffer getMailboxA() { return mailboxA; }

    @Override
    public void run() {
        Thread writer = new Thread(this::writerLoop, "agent-" + id + "-writer");
        Thread reader = new Thread(this::readerLoop, "agent-" + id + "-reader");

        writer.start();
        reader.start();
        try {
            writer.join();
            reader.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void writerLoop() {
        Random rnd = new Random();
        for (int i = 0; i < messagesToSend; i++) {
            int v = rnd.nextInt(100);
            int packed = id * 1000 + v;      // упаковка (ownerId, value)
            mailboxCenter.put(packed);
            System.out.printf("[Agent %d] отправил v=%d%n", id, v);
            try { Thread.sleep(30 + rnd.nextInt(70)); }
            catch (InterruptedException e) { return; }
        }
    }

    private void readerLoop() {
        for (int i = 0; i < messagesToSend; i++) {
            int res = mailboxA.get();
            System.out.printf("[Agent %d] получил ответ %d%n", id, res);
        }
    }
}
