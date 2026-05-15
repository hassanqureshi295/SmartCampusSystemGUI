package service;

import interfaces.Notifiable;

import java.util.ArrayList;

public class NotificationManager {

    private ArrayList<String> notificationLog;

    public NotificationManager() {
        this.notificationLog = new ArrayList<>();
    }


    public void sendNotification(Notifiable entity, String message) {

        if (entity == null || message == null || message.isEmpty()) {
            System.out.println("Invalid notification request");
            return;
        }

        entity.sendNotification(message);
        notificationLog.add(message);
    }


    public void sendBulkNotification(ArrayList<Notifiable> entities, String message) {

        if (entities == null || message == null || message.isEmpty()) {
            System.out.println("Invalid bulk notification request");
            return;
        }

        for (Notifiable entity : entities) {
            if (entity != null) {
                entity.sendNotification(message);
            }
        }

        notificationLog.add("BULK: " + message);
    }


    public void systemAlert(String message) {

        System.out.println("SYSTEM ALERT: " + message);
        notificationLog.add("SYSTEM: " + message);
    }


    public ArrayList<String> getNotificationLog() {
        return notificationLog;
    }

    public void printLogs() {

        System.out.println("\n=== NOTIFICATION LOGS ===");

        for (String log : notificationLog) {
            System.out.println(log);
        }

        System.out.println("========================\n");
    }
}