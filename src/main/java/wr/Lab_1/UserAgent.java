package wr.Lab_1;
import java.util.concurrent.CountDownLatch;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

public class UserAgent extends Agent implements Runnable {

    private Agent moderator;
    private Thread transportThread;
    private Thread processingThread;
    private final CountDownLatch responseLatch = new CountDownLatch(8);
    public enum UserState {
        SENDING_MESSAGES,
        WAITING_RESPONSES,
        SAVING_RESPONSE,
        STOPPED
    }
    private UserState state = UserState.SENDING_MESSAGES;
    private String[] messages;
    private int messageIndex = 0;

    private Message receivedMessage;


    public UserAgent(Agent moderator) {
        super(10);
        this.moderator = moderator;
    }
    public UserState getState() {
        return state;
    }
    public void setMessages(String[] messages) {
        this.messages = messages;
    }

    public void setModerator(Agent moderator) {
        this.moderator = moderator;
    }

    public void generateMessage(String text) throws InterruptedException {
        Message message = createMessage(null, text, null, text);
        Log.info("USER", "Отправка сообщения №" + message.getId()
                + ": " + text);

        outbox.put(message);
    }

    private void saveResponse(Message message) {

        Log.info("USER", "Получен ответ на сообщение №"
                + message.getReplyToId() + ": " + message.getText());

        try (FileWriter writer = new FileWriter(
                "C:\\Users\\marty\\Desktop\\1 семестр\\Распредел_сист Жевнерчук\\concurrencyhw_one\\src\\main\\java\\wr\\Lab_1\\results.txt",
                true)) {

            writer.write("Сообщение User: " + message.getDisplayText() + "\n");
            writer.write("Ответ Bot: " + message.getText() + "\n");
            writer.write("===\n");

        } catch (IOException e) {
            Log.info("USER", "Ошибка записи в файл: " + e.getMessage());
        }
    }

    private void transport() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Message message = outbox.receive();


                Log.info("USER", "Передача сообщения №" + message.getId()
                        + " модератору");

                send(message, moderator);

            } catch (InterruptedException e) { Thread.currentThread().interrupt();}
        }
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                switch (state) {

                    case SENDING_MESSAGES:

                        if (messageIndex < messages.length) {

                            generateMessage(messages[messageIndex]);
                            messageIndex++;

                            if (messageIndex < messages.length) {
                                int delay = ThreadLocalRandom.current()
                                        .nextInt(500, 1501);

                                Thread.sleep(delay);
                            }

                        } else {
                            state = UserState.WAITING_RESPONSES;
                        }

                        break;

                    case WAITING_RESPONSES:

                        receivedMessage = inbox.receive(); // Получение от другого агента
                        agentClock.updateTime(receivedMessage.getTimestamp()); // Обновление часов
                        state = UserState.SAVING_RESPONSE;

                        break;

                    case SAVING_RESPONSE:

                        saveResponse(receivedMessage);

                        responseLatch.countDown();

                        if (responseLatch.getCount() == 0) {
                            state = UserState.STOPPED;
                        } else {
                            state = UserState.WAITING_RESPONSES;
                        }

                        break;

                    case STOPPED:
                        return;
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    public void awaitResponses() throws InterruptedException {
        responseLatch.await();
    }

    public void start() {
        transportThread = new Thread(this::transport);
        processingThread = new Thread(this);

        transportThread.start();
        processingThread.start();
    }

    public void stop() {
        transportThread.interrupt();
        processingThread.interrupt();
    }
}

