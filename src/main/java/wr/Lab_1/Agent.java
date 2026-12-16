package wr.Lab_1;
import wr.Lab_1.Logic_Time.LamportClock;
import wr.Lab_1.Logic_Time.TS;

public abstract class Agent {

    protected final Mailbox inbox;
    protected final Mailbox outbox;
    // ----------------------
    protected final LamportClock agentClock;
    // ----------------------


    public Agent(int mailboxCapacity) {
        this.inbox = new Mailbox(mailboxCapacity);
        this.outbox = new Mailbox(mailboxCapacity);
        this.agentClock = new LamportClock();
    }

    // Отправка сообщения другому агенту
    protected void send(Message message, Agent receiver)
            throws InterruptedException { receiver.inbox.put(message);  }

    // Доступ к входящей очереди
    public Mailbox getInbox() {
        return inbox;
    }

    // Создание сообщения с меткой времени
    protected Message createMessage(
            Integer replyToId,
            String text,
            Boolean allowed,
            String displayText
    ) {
        agentClock.next();  // Увеличить часы на 1
        TS ts = agentClock.getTS(); // Получить временную метку
        Log.info("CLOCK", "Создано сообщение. Timestamp: " + ts.print() );
        return new Message(replyToId, text, allowed, displayText, ts);
    }

}