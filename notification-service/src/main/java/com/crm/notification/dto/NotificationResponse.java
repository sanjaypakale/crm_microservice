package com.crm.notification.dto;

import com.crm.notification.model.NotificationStatus;
import java.time.Instant;

public record NotificationResponse(
        Long id,
        String eventType,
        String message,
        String recipientEmail,
        Long entityId,
        NotificationStatus status,
        Instant createdAt
) {}
