package com.fintech.notification.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/notifications")
public class NotificationController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getNotifications(
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(Map.of(
            "status", 200,
            "data", List.of(),
            "message", "Notifications retrieved"
        ));
    }
}