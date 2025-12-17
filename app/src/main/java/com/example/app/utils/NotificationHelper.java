package com.example.app.utils;

import android.util.Log;
import androidx.core.content.ContextCompat;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;

public class NotificationHelper {
    private Context context;

    // Константы для ID уведомлений
    public static final int NOTIFICATION_ID = 1001;
    public static final int MORNING_DIGEST_ID = 2001;
    public static final int TASK_BASE_ID = 3000;
    public static final int OVERDUE_BASE_ID = 4000;
    public static final int DAILY_CHECK_NOTIFICATION_ID = 1002;
    public static final String CHANNEL_ID = "task_reminder_channel";
    public static final String CHANNEL_NAME = "Напоминания о задачах";
    public static final String CHANNEL_DESC = "Уведомления о предстоящих и просроченных задачах";


    public NotificationHelper(Context context) {
        this.context = context;
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance);
            channel.setDescription(CHANNEL_DESC);
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            channel.enableVibration(true);

            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            manager.createNotificationChannel(channel);
        }
    }

    // ПРОВЕРКА РАЗРЕШЕНИЯ (добавьте этот метод)
    public boolean canShowNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        return true; // Для Android ниже 13 разрешение не требуется
    }

    // Метод для показа уведомления о задаче
    public void showTaskReminder(String taskTitle, String dueDate, boolean isOverdue) {
        // Проверяем разрешение
        if (!canShowNotifications()) {
            return; // Не показываем, если нет разрешения
        }

        String title = isOverdue ? "⚠️ ПРОСРОЧЕНО: " + taskTitle : "📅 Напоминание: " + taskTitle;
        String message = isOverdue ? "Задача просрочена! Срок: " + dueDate : "Срок выполнения: " + dueDate;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build());
    }

    // Метод для тестового уведомления
    public void showTestNotification() {
        // Проверяем разрешение
        if (!canShowNotifications()) {
            return; // Не показываем, если нет разрешения
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("✅ Task Manager работает!")
                .setContentText("Уведомления настроены правильно")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID + 1, builder.build());
    }

    // Проверка, включены ли уведомления
    public boolean areNotificationsEnabled() {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
                && canShowNotifications();  // Добавили проверку разрешения
    }
    // ==================== НОВЫЕ МЕТОДЫ ДЛЯ ЗАДАЧ ====================

    /**
     * 1. Утренний дайджест задач на день
     */
    public void showMorningDigest(int totalTasks, int highPriority,
                                  int mediumPriority, int lowPriority, String date) {
        // Проверяем разрешение
        if (!canShowNotifications()) {
            Log.w("NotificationHelper", "📵 Нет разрешения на уведомления");
            return;
        }

        try {
            // Формируем текст
            String content = totalTasks + " задач на " + date;
            if (highPriority > 0) {
                content += ", " + highPriority + " срочные";
            }

            // Создаем подробное сообщение
            String bigText = "🌅 Ваш план на " + date + ":\n\n";
            bigText += "📋 Всего задач: " + totalTasks + "\n";
            bigText += "🔥 Высокий приоритет: " + highPriority + "\n";
            bigText += "⚡ Средний приоритет: " + mediumPriority + "\n";
            bigText += "💤 Низкий приоритет: " + lowPriority + "\n\n";

            if (totalTasks == 0) {
                bigText += "🎉 Отличный день для отдыха!";
            } else if (highPriority > 0) {
                bigText += "💪 Начните с задач высокого приоритета!";
            } else {
                bigText += "✨ У вас всё под контролем!";
            }

            // Создаем уведомление
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_email)
                    .setContentTitle("🌅 Доброе утро!")
                    .setContentText(content)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(bigText))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setGroup("task_group") // Группируем уведомления
                    .setGroupSummary(true);

            // Показываем уведомление
            NotificationManagerCompat.from(context).notify(MORNING_DIGEST_ID, builder.build());

            Log.d("NotificationHelper", "✅ Утренний дайджест отправлен");

        } catch (Exception e) {
            Log.e("NotificationHelper", "❌ Ошибка утреннего дайджеста", e);
        }
    }

    /**
     * 2. Уведомление о предстоящей задаче (за 1 час)
     */
    public void showUpcomingTaskNotification(String taskTitle, String dueTime,
                                             String category, String priority) {
        if (!canShowNotifications()) return;

        try {
            // Определяем иконку по приоритету
            int icon = android.R.drawable.ic_dialog_info;
            if ("high".equalsIgnoreCase(priority)) {
                icon = android.R.drawable.stat_notify_sync;
            }

            // Формируем текст
            String priorityText = "";
            if ("high".equalsIgnoreCase(priority)) {
                priorityText = " 🔥";
            } else if ("medium".equalsIgnoreCase(priority)) {
                priorityText = " ⚡";
            }

            // Создаем уведомление
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(icon)
                    .setContentTitle("⏰ " + taskTitle + priorityText)
                    .setContentText("Через 1 час • " + category + " • " + dueTime)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("Задача '" + taskTitle + "'\n" +
                                    "⏰ Начало через 1 час (" + dueTime + ")\n" +
                                    "📁 Категория: " + category + "\n" +
                                    "🚨 Приоритет: " + priority + "\n\n" +
                                    "Подготовьтесь к выполнению!"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setGroup("task_group");

            // Генерируем уникальный ID для каждой задачи
            int notificationId = TASK_BASE_ID + taskTitle.hashCode() % 10000;
            NotificationManagerCompat.from(context).notify(notificationId, builder.build());

            Log.d("NotificationHelper", "✅ Напоминание о задаче отправлено: " + taskTitle);

        } catch (Exception e) {
            Log.e("NotificationHelper", "❌ Ошибка уведомления о задаче", e);
        }
    }

    /**
     * 3. Уведомление о просроченной задаче
     */
    public void showOverdueTaskNotification(String taskTitle, int overdueDays,
                                            String category, String priority) {
        if (!canShowNotifications()) return;

        try {
            // Формируем текст дней
            String daysText;
            if (overdueDays == 1) {
                daysText = "1 день";
            } else if (overdueDays >= 2 && overdueDays <= 4) {
                daysText = overdueDays + " дня";
            } else {
                daysText = overdueDays + " дней";
            }

            // Создаем уведомление
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.stat_sys_warning)
                    .setContentTitle("⚠️ ПРОСРОЧЕНО: " + taskTitle)
                    .setContentText("На " + daysText + " • " + category)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText("Задача '" + taskTitle + "'\n" +
                                    "⛔ Просрочена на " + daysText + "\n" +
                                    "📁 Категория: " + category + "\n" +
                                    "🚨 Приоритет: " + priority + "\n\n" +
                                    "Пожалуйста, выполните как можно скорее!"))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setGroup("task_group");

            // Генерируем уникальный ID
            int notificationId = OVERDUE_BASE_ID + taskTitle.hashCode() % 10000;
            NotificationManagerCompat.from(context).notify(notificationId, builder.build());

            Log.d("NotificationHelper", "✅ Уведомление о просрочке отправлено: " + taskTitle);

        } catch (Exception e) {
            Log.e("NotificationHelper", "❌ Ошибка уведомления о просрочке", e);
        }
    }
}