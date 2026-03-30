package com.capg.pharma.notificationservice.controller;

import com.capg.pharma.notificationservice.dto.NotificationRequest;
import com.capg.pharma.notificationservice.listener.NotificationListener;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/*
 * NotificationController Class
 *
 * REST endpoint for direct notification delivery (HTTP trigger).
 * Delegates to the same NotificationListener used by RabbitMQ,
 * so both paths send real emails via Gmail SMTP.
 * Base path: /api/notifications
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Direct notification delivery endpoint")
public class NotificationController {

    private final NotificationListener notificationListener;

    /* Method: NotificationController (constructor)
     * Description: Injects the NotificationListener dependency.
     * @param notificationListener - handles the actual email sending
     */
    public NotificationController(NotificationListener notificationListener) {
        this.notificationListener = notificationListener;
    }

    /* Method: send
     * Description: Sends a notification email directly via HTTP (bypasses RabbitMQ).
     *              Useful for testing email delivery without placing an order.
     * @param req - the notification request with recipient, subject, message, and type
     * @return 200 OK with a confirmation message
     */
    @PostMapping("/send")
    @Operation(summary = "Send a notification email directly (HTTP)")
    public ResponseEntity<String> send(@RequestBody NotificationRequest req) {
        notificationListener.handleNotification(req);
        return ResponseEntity.ok("Notification sent to: " + req.getRecipientEmail());
    }
}
