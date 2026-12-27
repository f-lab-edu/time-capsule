package com.project.timecapsule.capsule;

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
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.InstanceOfAssertFactories.collection;
import static org.assertj.core.api.InstanceOfAssertFactories.map;
import static org.mockito.Mockito.mockStatic;

@DisplayName("캡슐 컨텐츠 작성 테스트")
class CapsuleContentTest {

    private User creator;
    private UUID participantId;
    private UUID singleCapsuleId;
    private UUID multiCapsuleId;
    private LocalDateTime buryDeadlineAt;
    private Capsule singleCapsule;
    private Capsule multiCapsule;

    @BeforeEach
    void beforeEach() {
        creator = new User("생성자", "password");
        participantId = UUID.fromString("00000000-0000-0000-0000-000000000003");
        singleCapsuleId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        multiCapsuleId = UUID.fromString("00000000-0000-0000-0000-000000000002");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime openAt = now.plusYears(1);
        buryDeadlineAt = now.plusDays(7);
        Location location = new Location("서울숲", 37.55, 127.04);

        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(singleCapsuleId, multiCapsuleId);
            singleCapsule = creator.createCapsule("싱글 캡슐", openAt, location,
                    new SingleCapsulePolicy());
            multiCapsule = creator.createCapsule("멀티 캡슐", openAt, location,
                    new MultiCapsulePolicy(5, buryDeadlineAt));
        }
    }

    @Test
    void 싱글_캡슐_생성자는_컨텐츠를_작성할_수_있다() {
        // given
        String body = "미래의 나에게 남기는 컨텐츠";
        UUID contentId = UUID.fromString("00000000-0000-0000-0000-000000000004");

        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(contentId);
            CapsuleContent expected = CapsuleContent.create(singleCapsuleId, creator.getId(), body);

            // when
            singleCapsule.addContent(creator.getId(), body);

            // then
            assertThat(singleCapsule)
                    .extracting("contents", collection(CapsuleContent.class))
                    .singleElement()
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(expected);
        }
    }

    @Test
    void 멀티_캡슐_생성자는_컨텐츠를_작성할_수_있다() {
        // given
        String body = "친구들과 함께 남기는 컨텐츠";
        UUID contentId = UUID.fromString("00000000-0000-0000-0000-000000000004");

        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(contentId);
            CapsuleContent expected = CapsuleContent.create(multiCapsuleId, creator.getId(), body);

            // when
            multiCapsule.addContent(creator.getId(), body);

            // then
            assertThat(multiCapsule)
                    .extracting("contents", collection(CapsuleContent.class))
                    .singleElement()
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(expected);
        }
    }

    @Test
    void 멀티_캡슐_참여자는_자신의_컨텐츠를_작성할_수_있다() {
        // given
        multiCapsule.registerMember(participantId, CapsuleMemberRole.PARTICIPANT);
        String body = "친구들과 함께 남기는 컨텐츠";
        UUID contentId = UUID.fromString("00000000-0000-0000-0000-000000000004");

        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(contentId);
            CapsuleContent expected = CapsuleContent.create(multiCapsuleId, participantId, body);

            // when
            multiCapsule.addContent(participantId, body);

            // then
            assertThat(multiCapsule)
                    .extracting("contents", collection(CapsuleContent.class))
                    .singleElement()
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(expected);
        }
    }

    @Test
    void 멀티_캡슐_멤버가_아니면_컨텐츠를_작성할_수_없다() {
        // when, then
        assertThatThrownBy(() -> multiCapsule.addContent(participantId, "다른 캡슐의 컨텐츠"))
                .isInstanceOf(IllegalStateException.class);
    }

    @ParameterizedTest
    @EnumSource(value = CapsuleStatus.class, names = {"BURIED", "OPENED", "DELETED"})
    void 작성_중인_캡슐이_아니면_컨텐츠를_추가할_수_없다(CapsuleStatus status) {
        // given
        ReflectionTestUtils.setField(singleCapsule, "status", status);

        // when, then
        assertThatThrownBy(() -> singleCapsule.addContent(creator.getId(), "추가 컨텐츠"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 멀티_캡슐은_묻기_예정_시각_직전까지_컨텐츠를_작성할_수_있다() {
        // given
        LocalDateTime now = buryDeadlineAt.minusSeconds(1);

        try (MockedStatic<LocalDateTime> mockedTime = mockStatic(LocalDateTime.class)) {
            mockedTime.when(LocalDateTime::now).thenReturn(now);

            // when
            multiCapsule.addContent(creator.getId(), "마감 직전 컨텐츠");

            // then
            assertThat(multiCapsule)
                    .extracting("contents", collection(CapsuleContent.class))
                    .hasSize(1);
        }
    }

    @Test
    void 멀티_캡슐_멤버가_담기_완료를_표시한다() {
        // given
        multiCapsule.registerMember(participantId, CapsuleMemberRole.PARTICIPANT);

        // when
        multiCapsule.completeContents(participantId);

        // then
        assertThat(multiCapsule)
                .extracting("members", map(UUID.class, Boolean.class))
                .containsOnly(entry(creator.getId(), false), entry(participantId, true));
    }

    @Test
    void 이미_담기_완료한_멤버가_다시_담기_완료해도_완료_상태가_유지된다() {
        // given
        multiCapsule.registerMember(participantId, CapsuleMemberRole.PARTICIPANT);
        multiCapsule.completeContents(participantId);

        // when
        multiCapsule.completeContents(participantId);

        // then
        assertThat(multiCapsule)
                .extracting("members", map(UUID.class, Boolean.class))
                .containsEntry(participantId, true);
    }

    @Test
    void 캡슐_멤버가_아니면_담기_완료를_표시하거나_취소할_수_없다() {
        // when, then
        assertThatThrownBy(() -> multiCapsule.completeContents(participantId))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> multiCapsule.cancelContentsCompletion(participantId))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 담기_완료한_멤버는_컨텐츠를_작성할_수_없다() {
        // given
        multiCapsule.registerMember(participantId, CapsuleMemberRole.PARTICIPANT);
        multiCapsule.completeContents(participantId);

        // when, then
        assertThatThrownBy(() -> multiCapsule.addContent(participantId, "추가 컨텐츠"))
                .isInstanceOf(IllegalStateException.class);
    }

}
