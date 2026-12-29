package com.project.timecapsule.notification;

import com.project.timecapsule.enums.NotificationStatus;
import com.project.timecapsule.enums.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public class Notification {

    private static final int MAX_SEND_COUNT = 3;

    private final UUID id;
    private final UUID userId;
    private final UUID capsuleId;
    private final NotificationType type;
    private NotificationStatus status;
    private final LocalDateTime scheduledAt;
    private final LocalDateTime createdAt;

    private int sendCount;
    private LocalDateTime sentAt;
    private LocalDateTime failedAt;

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

    public boolean canSend(boolean capsuleOpened, LocalDateTime now) {
        //알림을 보낼 수 있는 조건
        if (!now.isBefore(scheduledAt) && !capsuleOpened && sendCount < MAX_SEND_COUNT) {
            return true;
        }
        return false;
    }

    private void markSent(LocalDateTime now) {
        this.status = NotificationStatus.SENT;
        this.sendCount++;
        this.sentAt = now;
    }

    public void markFailed(LocalDateTime now) {
        this.status = NotificationStatus.FAILED;
        this.failedAt = now;
    }

    public void send(boolean capsuleOpened, LocalDateTime now) {
        if (!canSend(capsuleOpened, now)) {
            return;
        }
        //실제로 메시지를 전달한다 (아직 구현되지 않음)
        markSent(now);
    }

}
