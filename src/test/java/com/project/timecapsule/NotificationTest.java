package com.project.timecapsule;

import com.project.timecapsule.enums.NotificationStatus;
import com.project.timecapsule.enums.NotificationType;
import com.project.timecapsule.notification.Notification;
import com.project.timecapsule.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mockStatic;

@DisplayName("알림 테스트")
class NotificationTest {

    private User user;
    private UUID capsuleId;
    private UUID notificationId;
    private LocalDateTime scheduledAt;

    @BeforeEach
    void beforeEach() {
        user = new User("수신자", "password");
        capsuleId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        notificationId = UUID.fromString("00000000-0000-0000-0000-000000000003");
        scheduledAt = LocalDateTime.now().plusYears(1);
    }

    @Test
    void 알림을_생성하면_발송_대기_상태가_된다() {
        // given
        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(notificationId);
            Notification expected = new Notification(
                    user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);

            // when
            Notification actual = Notification.create(
                    user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);

            // then
            assertThat(actual).extracting("status").isEqualTo(NotificationStatus.PENDING);
            assertThat(actual)
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(expected);
        }
    }

    @Test
    void 발송_예정_시각이_되면_알림을_발송할_수_있다() {
        // given
        Notification notification = Notification.create(
                user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);

        // when
        notification.send(false, scheduledAt);

        // then
        assertThat(notification)
                .extracting("status", "sendCount", "sentAt")
                .containsExactly(NotificationStatus.SENT, 1, scheduledAt);
    }

    @Test
    void 발송_예정_시각_전에는_알림을_발송할_수_없다() {
        // given
        Notification notification = Notification.create(
                user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);

        // when
        notification.send(false, scheduledAt.minusSeconds(1));

        // then
        assertThat(notification)
                .extracting("status", "sendCount")
                .containsExactly(NotificationStatus.PENDING, 0);
    }

    @Test
    void 수신자가_캡슐을_열지_않았다면_알림을_다시_발송할_수_있다() {
        // given
        Notification notification = Notification.create(
                user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);
        notification.send(false, scheduledAt);

        // when
        notification.send(false, scheduledAt.plusDays(1));

        // then
        assertThat(notification)
                .extracting("sendCount", "sentAt")
                .containsExactly(2, scheduledAt.plusDays(1));
    }

    @Test
    void 알림을_3번_발송했다면_더_이상_발송하지_않는다() {
        // given
        Notification notification = Notification.create(
                user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);
        notification.send(false, scheduledAt);
        notification.send(false, scheduledAt.plusDays(1));
        notification.send(false, scheduledAt.plusDays(2));

        // when
        notification.send(false, scheduledAt.plusDays(3));

        // then
        assertThat(notification)
                .extracting("sendCount", "sentAt")
                .containsExactly(3, scheduledAt.plusDays(2));
    }

    @Test
    void 수신자가_캡슐을_열었다면_알림을_다시_발송하지_않는다() {
        // given
        Notification notification = Notification.create(
                user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);
        notification.send(false, scheduledAt);

        // when
        notification.send(true, scheduledAt.plusDays(1));

        // then
        assertThat(notification)
                .extracting("sendCount", "sentAt")
                .containsExactly(1, scheduledAt);
    }

    @Test
    void 발송에_실패하면_실패_상태가_된다() {
        // given
        Notification notification = Notification.create(
                user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);

        // when
        notification.markFailed(scheduledAt);

        // then
        assertThat(notification)
                .extracting("status", "failedAt")
                .containsExactly(NotificationStatus.FAILED, scheduledAt);
    }

    @Test
    void 발송에_실패한_알림은_다시_발송할_수_있다() {
        // given
        Notification notification = Notification.create(
                user.getId(), capsuleId, NotificationType.CAPSULE_OPENED, scheduledAt);
        notification.markFailed(scheduledAt);

        // when
        notification.send(false, scheduledAt.plusDays(1));

        // then
        assertThat(notification)
                .extracting("status", "sendCount", "sentAt")
                .containsExactly(NotificationStatus.SENT, 1, scheduledAt.plusDays(1));
    }
}
