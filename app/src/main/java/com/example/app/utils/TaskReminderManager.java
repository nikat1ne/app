package com.example.app.utils;

import android.content.Context;
import android.util.Log;
import com.example.app.data.local.AppDatabase;
import com.example.app.data.local.dao.TaskDao;
import com.example.app.data.local.entities.TaskEntity;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TaskReminderManager {
    private Context context;
    private NotificationHelper notificationHelper;
    private TaskDao taskDao;
    private ScheduledExecutorService scheduler;

    public TaskReminderManager(Context context) {
        this.context = context;
        this.notificationHelper = new NotificationHelper(context);
        this.taskDao = AppDatabase.getInstance(context).taskDao();
        this.scheduler = Executors.newScheduledThreadPool(1);
    }

    public void startAllReminders() {
        Log.d("TaskReminder", "🚀 Запуск системы уведомлений...");

        // Для теста - просто проверяем сразу
        checkImmediately();

        Log.d("TaskReminder", "✅ Система уведомлений запущена");
    }

    public void stopAllReminders() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            Log.d("TaskReminder", "🛑 Система уведомлений остановлена");
        }
    }

    // Упрощенная проверка сразу при запуске
    private void checkImmediately() {
        new Thread(() -> {
            try {
                Thread.sleep(3000); // Ждем 3 секунды
                showTestDigest(); // Тестовый дайджест
                Log.d("TaskReminder", "✅ Тестовая проверка завершена");
            } catch (InterruptedException e) {
                Log.e("TaskReminder", "❌ Ошибка проверки", e);
            }
        }).start();
    }

    // Тестовый утренний дайджест
    private void showTestDigest() {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            String todayStr = dateFormat.format(new Date());

            notificationHelper.showMorningDigest(
                    5,  // Всего задач
                    2,  // Высокий приоритет
                    2,  // Средний приоритет
                    1,  // Низкий приоритет
                    todayStr
            );

            Log.d("TaskReminder", "🌅 Тестовый дайджест отправлен");

        } catch (Exception e) {
            Log.e("TaskReminder", "❌ Ошибка тестового дайджеста", e);
        }
    }

    // Упрощенный метод получения задач (для теста)
    private List<TaskEntity> getTasksForDate(Date date) {
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            Date startDate = cal.getTime();

            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            Date endDate = cal.getTime();

            return taskDao.getTasksByDateRange(startDate, endDate);

        } catch (Exception e) {
            Log.e("TaskReminder", "❌ Ошибка получения задач", e);
            return new java.util.ArrayList<>();
        }
    }
}