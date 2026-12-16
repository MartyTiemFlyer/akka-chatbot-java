package wr.Lab_1;
import java.util.concurrent.ThreadLocalRandom;

public class BotAgent extends Agent implements Runnable {

    private Agent user;
    private Thread transportThread;
    private Thread processingThread;

    public BotAgent(Agent user) {
        super(10);
        this.user = user;
    }

    /* ------- state  ------- */
    public enum BotState {
        WAITING,
        GENERATING_RESPONSE,
        SENDING_RESPONSE,
        STOPPED
    }
    private volatile BotState state = BotState.WAITING;

    private Message currentMessage;
    private Message response;
    public BotState getState() {
        return state;
    }
    /* --------------------- */

    private String generateResponse(Message message) {

        if (Boolean.FALSE.equals(message.isAllowed())) {
            return "Ваше сообщение заблокировано модератором.";
        }

        String text = message.getText().toLowerCase();
        // Проверка подстроки
        if (text.contains("привет")) { return "Привет! Рад тебя видеть.";}
        if (text.contains("?")) { return "Интересный вопрос! Попробую помочь.."; }
        if (text.contains("пока")) { return "До встречи!";}

        return "Я получил твоё сообщение.";
    }

    private void transport() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Message message = outbox.receive();

                Log.info("BOT", "Передача ответа пользователю"
                        + " на сообщение №" + message.getReplyToId());

                send(message, user);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                switch (state) {

                    case WAITING:
                        currentMessage = inbox.receive(); // Получение от другого агента
                        int oldTime = agentClock.getTS().getIntTime();
                        agentClock.updateTime(currentMessage.getTimestamp()); // Обновление часов

                        Log.info("CLOCK-BOT", "BOT получил сообщение №"
                                + currentMessage.getId()
                                + ". Часы: " + oldTime
                                + " -> " + agentClock.getTS().getIntTime());

                        state = BotState.GENERATING_RESPONSE;
                        break;

                    case GENERATING_RESPONSE:
                        if (Boolean.TRUE.equals(currentMessage.isAllowed())) {
                            int delay = ThreadLocalRandom.current()
                                    .nextInt(500, 1001);
                            Thread.sleep(delay);
                        }

                        response = createMessage(
                                currentMessage.getReplyToId(),
                                generateResponse(currentMessage),
                                null,
                                currentMessage.getDisplayText()
                        );

                        Log.info("CLOCK-BOT", "Сформирован ответ на сообщение №"
                                + currentMessage.getId() + " [" + agentClock.getTS().getIntTime() + "] "  );

                        state = BotState.SENDING_RESPONSE;
                        break;

                    case SENDING_RESPONSE:
                        outbox.put(response);

                        currentMessage = null;
                        response = null;

                        state = BotState.WAITING;
                        break;

                    case STOPPED:
                        return;
                }

            } catch (InterruptedException e) {
                state = BotState.STOPPED;
                Thread.currentThread().interrupt();
            }
        }
    }

    public void start() {
        transportThread = new Thread(this::transport);
        processingThread = new Thread(this);

        transportThread.start();
        processingThread.start();
    }

    public void stop() {
        state = BotState.STOPPED;
        transportThread.interrupt();
        processingThread.interrupt();
    }
}