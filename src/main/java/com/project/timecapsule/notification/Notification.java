package com.project.timecapsule.notification;

import com.project.timecapsule.enums.NotificationStatus;
import com.project.timecapsule.enums.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public class Notification {

    private final UUID id;
    private final UUID userId;
    private final UUID capsuleId;
    private final NotificationType type;
    private NotificationStatus status;
    private final LocalDateTime scheduledAt;
    private final LocalDateTime createdAt;

    public Notification(UUID userId, UUID capsuleId, NotificationType type, LocalDateTime scheduledAt) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.capsuleId = capsuleId;
        this.type = type;
        this.status = NotificationStatus.PENDING;
        this.scheduledAt = scheduledAt;
        this.createdAt = LocalDateTime.now();
    }

    public static Notification create(UUID userId, UUID capsuleId, NotificationType type,
                                      LocalDateTime scheduledAt) {
        return new Notification(userId, capsuleId, type, scheduledAt);
    }

}
