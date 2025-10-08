package com.example.notification.controller;

import com.example.notification.model.Notification;
import com.example.notification.repository.NotificationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class NotificationController {

    private final NotificationRepository repo;
    private final List<String> logMessages = new ArrayList<>(); // store notifications + gateway logs

    public NotificationController(NotificationRepository repo) {
        this.repo = repo;
    }

    // Save a new notification
    @PostMapping("/notify")
    public ResponseEntity<?> notify(@RequestBody Notification n) {
        try {
            Notification saved = repo.save(n);
            String msg = "Notification saved: " + saved.getSubject();
            System.out.println(msg);
            logMessages.add(msg);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace();
            logMessages.add("Error saving notification: " + e.getMessage());
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    // Return all notifications
    @GetMapping("/notifications")
    public List<Notification> all() {
        try {
            return repo.findAll();
        } catch (Exception e) {
            e.printStackTrace();
            logMessages.add("Error fetching notifications: " + e.getMessage());
            return List.of();
        }
    }

    // Test endpoint
    @GetMapping("/notify")
    public String testNotify() {
        return "Notification Service is running!";
    }

    // Endpoint to receive gateway logs
    @PostMapping("/logs")
    public ResponseEntity<String> receiveLog(@RequestBody String log) {
        logMessages.add(log);
        System.out.println("[NotificationService] Received log: " + log);
        return ResponseEntity.ok("Log received");
    }

    // Return all logs + notifications dynamically
    @GetMapping("/notifications/test")
    public List<String> getLogs() {
        return logMessages;
    }
}
