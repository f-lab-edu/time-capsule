package com.project.timecapsule;

import com.project.timecapsule.capsule.Capsule;
import com.project.timecapsule.capsule.CapsuleMember;
import com.project.timecapsule.capsule.Location;
import com.project.timecapsule.capsule.policy.MultiCapsulePolicy;
import com.project.timecapsule.capsule.policy.SingleCapsulePolicy;
import com.project.timecapsule.enums.CapsuleMemberRole;
import com.project.timecapsule.enums.CapsuleStatus;
import com.project.timecapsule.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.collection;
import static org.mockito.Mockito.mockStatic;

@DisplayName("캡슐 참여 테스트")
class CapsuleJoinTest {

    private User creator;
    private User participant;
    private UUID multiCapsuleId;
    private Location location;
    private LocalDateTime openAt;
    private LocalDateTime buryDeadlineAt;
    private Capsule multiCapsule;

    @BeforeEach
    void beforeEach() {
        creator = new User("생성자", "password");
        participant = new User("참여자", "password");
        multiCapsuleId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        location = new Location("서울숲", 37.55, 127.04);

        LocalDateTime now = LocalDateTime.now();
        openAt = now.plusYears(1);
        buryDeadlineAt = now.plusDays(7);

        //멀티캡슐 생성
        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(multiCapsuleId);
            multiCapsule = creator.createCapsule("멀티 캡슐", openAt, location,
                    new MultiCapsulePolicy(5, buryDeadlineAt));
        }
    }

    @Test
    void 멀티_캡슐에_참여하면_참여자_역할로_등록된다() {
        // when
        CapsuleMember actual = participant.joinCapsule(multiCapsule);

        // then
        assertThat(actual)
                .extracting("capsuleId", "userId", "role")
                .containsExactly(multiCapsuleId, participant.getId(), CapsuleMemberRole.PARTICIPANT);
    }

    @Test
    void 싱글_캡슐에는_참여할_수_없다() {
        // given
        Capsule singleCapsule = creator.createCapsule("싱글 캡슐", openAt, location,
                new SingleCapsulePolicy());

        // when, then
        assertThatThrownBy(() -> participant.joinCapsule(singleCapsule))
                .isInstanceOf(IllegalStateException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void 묻기_예정_시각이_되었거나_지난_캡슐에는_참여할_수_없다(int minutes) {
        // given
        LocalDateTime now = buryDeadlineAt.plusMinutes(minutes);

        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class)) {
            mockedTime.when(LocalDateTime::now).thenReturn(now);

            // when, then
            assertThatThrownBy(() -> participant.joinCapsule(multiCapsule))
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @ParameterizedTest
    @EnumSource(value = CapsuleStatus.class, names = {"BURIED", "OPENED", "DELETED"})
    void 작성_단계가_아닌_캡슐에는_참여할_수_없다(CapsuleStatus status) {
        // given
        ReflectionTestUtils.setField(multiCapsule, "status", status);

        // when, then
        assertThatThrownBy(() -> participant.joinCapsule(multiCapsule))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 이미_참여한_사용자는_중복해서_참여할_수_없다() {
        // given
        participant.joinCapsule(multiCapsule);

        // when, then
        assertThatThrownBy(() -> participant.joinCapsule(multiCapsule))
                .isInstanceOf(IllegalStateException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 20})
    void 정원이_가득_찬_캡슐에는_참여할_수_없다(int maxMembers) {
        // given
        Capsule capsule = creator.createCapsule("멀티 캡슐", openAt, location,
                new MultiCapsulePolicy(maxMembers, buryDeadlineAt));

        for (int i = 1; i < maxMembers; i++) {
            new User("참여자" + i, "password").joinCapsule(capsule);
        }

        // when, then
        assertThatThrownBy(() -> participant.joinCapsule(capsule))
                .isInstanceOf(IllegalStateException.class);
    }
}
