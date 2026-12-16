package wr.Lab_1;

import wr.Lab_1.Logic_Time.TS;
import java.util.concurrent.atomic.AtomicInteger;

public class Message {

    private static final AtomicInteger counter = new AtomicInteger(0);

    private final int id;
    private final Integer replyToId; // ID исходного сообщения пользователя
    private final String text;
    private final Boolean allowed;
    private final String displayText;
    private final TS timestamp; // временная метка TS


    public Message(Integer replyToId, String text, Boolean allowed, String displayText, TS timestamp) {
        this.id = counter.incrementAndGet();
        this.replyToId = replyToId;
        this.text = text;
        this.allowed = allowed;
        this.displayText = displayText;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public Integer getReplyToId() {
        return replyToId;
    }

    public String getText() {
        return text;
    }

    public Boolean isAllowed() {
        return allowed;
    }

    public String getDisplayText() {
        return displayText;
    }

    public TS getTimestamp() {return timestamp;}
}