package wr.Lab_1;

import wr.resources.IBuffer;
import wr.resources.LSValueBuffer;
import wr.threads.AgentVersion2;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class App_Lab_1 {

    public static void main(String[] args) throws InterruptedException {

        UserAgent user = new UserAgent(null);
        ModeratorAgent moderator = new ModeratorAgent(null);
        BotAgent bot = new BotAgent(user);

        // Связываем агентов
        user.setModerator(moderator);
        moderator.setBot(bot);


        // Сообщения пользователя
        String[] messages = {
                "Приветик!",
                "Что ты умеешь?",
                "Сегодня хорошая погода",
                "сделайте мне разбан !",
                "Сколько сейчас времени?",
                "Пока!",
                "Расскажи что-нибудь интересное",
                "Спасибо за ответ!"
        };

        user.setMessages(messages);

        // Запускаем все потоки
        user.start();
        moderator.start();
        bot.start();


        // Ждём пока пользователь получит все 8 ответов
        user.awaitResponses();
        Log.info("APP", "STOP! Все сообщения обработаны.");

        // Останавливаем потоки
        user.stop();
        moderator.stop();
        bot.stop();
    }
}