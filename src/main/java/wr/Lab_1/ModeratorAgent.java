package wr.Lab_1;

import java.util.concurrent.ThreadLocalRandom;

public class ModeratorAgent extends Agent implements Runnable {

    private Agent bot;
    private Thread transportThread;
    private Thread processingThread;

    private final String[] forbiddenWords = {
            "спам", "реклама", "купите", "скидка", "акция",
            "промокод", "подпишись", "розыгрыш", "бесплатно", "заработок",
            "казино", "ставки", "кредит", "займ", "инвестиции",
            "криптовалюта", "биткоин", "обман", "мошенник", "взлом",
            "дурак", "идиот", "тупой", "глупый", "неудачник",
            "убью", "угроза", "ненавижу", "проклятие",
            "наркотики", "оружие", "взрывчатка",
            "скам", "жалоба", "админ", "модератор", "разбан"
    };


    public ModeratorAgent(Agent bot) {
        super(10);
        this.bot = bot;
    }
    // ----------- State -----------
    public enum ModeratorState {
        WAITING,
        CHECKING,
        PREPARING_RESULT,
        STOPPED
    }
    private volatile ModeratorState state = ModeratorState.WAITING;

    private Message currentMessage;
    private boolean allowed;

    public ModeratorState getState() {
        return state;
    }
    //------------------------------


    public void setBot(Agent bot) {
        this.bot = bot;
    }

    // Проверка сообщения и блок
    private boolean checkMessage(String text) {
        for (String word : forbiddenWords) {
            if (text.toLowerCase().contains(word)) {
                return false;
            }
        }

        return true;
    }

    private void transport() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Message message = outbox.receive();

                Log.info("MODERATOR", "Передача результата проверки боту"
                        + " (сообщение №" + message.getReplyToId() + ")");

                send(message, bot);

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

                        Log.info("CLOCK-MODERATOR", "MODERATOR получил сообщение №"
                                + currentMessage.getId()
                                + ". Часы: " + oldTime
                                + " -> " + agentClock.getTS().getIntTime()
                                );
                        state = ModeratorState.CHECKING;
                        break;

                    case CHECKING:

                        Log.info("MODERATOR", "CHECKING сообщения №"
                                + currentMessage.getId());

                        int delay = ThreadLocalRandom.current()
                                .nextInt(300, 701);
                        Thread.sleep(delay);

                        allowed = checkMessage(currentMessage.getText());

                        Log.info("MODERATOR", "Сообщение №"
                                + currentMessage.getId()
                                + (allowed ? " разрешено" : " заблокировано"));

                        state = ModeratorState.PREPARING_RESULT;
                        break;

                    case PREPARING_RESULT:

                        String resultText = allowed
                                ? currentMessage.getText()
                                : "*****";

                        Message result = createMessage(
                                currentMessage.getId(),
                                resultText,
                                allowed,
                                resultText
                        );

                        outbox.put(result);
                        currentMessage = null;
                        state = ModeratorState.WAITING;
                        break;

                    case STOPPED:
                        return;
                }

            } catch (InterruptedException e) {
                state = ModeratorState.STOPPED;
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
        state = ModeratorState.STOPPED;

        transportThread.interrupt();
        processingThread.interrupt();
    }
}