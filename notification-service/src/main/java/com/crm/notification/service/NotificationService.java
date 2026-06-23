package com.crm.notification.service;

import com.crm.notification.dto.NotificationResponse;
import com.crm.notification.model.Notification;
import com.crm.notification.model.NotificationStatus;
import com.crm.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public Notification save(String eventType, String message, String recipientEmail, Long entityId) {
        Notification notification = new Notification();
        notification.setEventType(eventType);
        notification.setMessage(message);
        notification.setRecipientEmail(recipientEmail);
        notification.setEntityId(entityId);
        notification.setStatus(NotificationStatus.SENT);

        Notification saved = notificationRepository.save(notification);
        log.info("Notification sent: [{}] {} -> {}", eventType, message, recipientEmail);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getAll() {
        return notificationRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public NotificationResponse getById(Long id) {
        return notificationRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Notification not found"));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getEventType(),
                notification.getMessage(),
                notification.getRecipientEmail(),
                notification.getEntityId(),
                notification.getStatus(),
                notification.getCreatedAt()
        );
    }
}
