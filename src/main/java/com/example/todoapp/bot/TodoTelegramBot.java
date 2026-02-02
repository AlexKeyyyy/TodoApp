package com.example.todoapp.bot;

import com.example.todoapp.config.BotConfig;
import com.example.todoapp.entitiy.Todo;
import com.example.todoapp.service.TodoService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

@Component
@AllArgsConstructor
public class TodoTelegramBot extends TelegramLongPollingBot {

    private final BotConfig botConfig;

    private final TodoService todoService;

    @Override
    public String getBotUsername() {
        return botConfig.getBotName();
    }

    @Override
    public String getBotToken() {
        return botConfig.getToken();
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            if (messageText.startsWith("/start")) {
                sendMessage(chatId, "Привет, я твой туду бот. Используй /help для списка команд.");
            }
            else if (messageText.startsWith("/help")) {
                String helpText = """
                    Доступные команды:
                    /list - показать все задачи
                    /add <текст> - добавить задачу
                    /done <id> - отметить задачу выполненной
                    /delete <id> - удалить задачу
                    """;
                sendMessage(chatId, helpText);
            }
            else if (messageText.startsWith("/list")) {
                handleListCommand(chatId);
            }
            else if (messageText.startsWith("/add")) {
                handleAddCommand(chatId, messageText);
            }
            else if (messageText.startsWith("/done")) {
                handleDoneCommand(chatId, messageText);
            }
            else if (messageText.startsWith("/delete")) {
                handleDeleteCommand(chatId, messageText);
            }
            else {
                sendMessage(chatId, "Неизвестная команда. Используй /help");
            }
        }

        else if (update.hasCallbackQuery()) {
            handleCallbackQuery(update.getCallbackQuery());
        }
    }

    private void handleListCommand(long chatId) {
        List<Todo> tasks = todoService.getAllTasks();

        if (tasks.isEmpty()) {
            sendMessage(chatId, "Пока нет задач. Добавь с помощью /add");
            return;
        }

        StringBuilder response = new StringBuilder("📋 Твои задачи:\n\n");
        for (Todo task : tasks) {
            String status = task.getCompleted() ? "✅" : "❌";
            response.append(String.format("%s %d. %s\n", status, task.getId(), task.getTitle()));
        }

        sendMessage(chatId, response.toString());
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void handleAddCommand(long chatId, String messageText) {
        String title = messageText.substring(5).trim();

        if (title.isEmpty()) {
            sendMessage(chatId, "Укажи название задачи после /add");
            return;
        }

        Todo newTask = new Todo();
        newTask.setTitle(title);
        newTask.setCompleted(false);

        Todo saved = todoService.addTask(newTask);
        sendMessage(chatId, "Задача добавлена с ID: " + saved.getId());
    }

    private void handleDeleteCommand(long chatId, String messageText) {
        try {
            Long taskId = Long.parseLong(messageText.substring(8).trim());
            todoService.deleteTask(taskId);
            sendMessage(chatId, "Задача удалена");
        } catch (NumberFormatException e) {
            sendMessage(chatId, "Неверный формат. Используй /delete <id>");
        } catch (Exception e) {
            sendMessage(chatId, "Задача не найдена");
        }
    }

    private void handleDoneCommand(long chatId, String messageText) {
        try {
            Long taskId = Long.parseLong(messageText.substring(6).trim());
            todoService.changeStatus(taskId);
            sendMessage(chatId, "Статус задачи изменен");
        } catch (NumberFormatException e) {
            sendMessage(chatId, "Неверный формат. Используй /done <id>");
        } catch (Exception e) {
            sendMessage(chatId, "Задача не найдена");
        }
    }

    private void handleCallbackQuery(CallbackQuery callbackQuery) {

    }
}
