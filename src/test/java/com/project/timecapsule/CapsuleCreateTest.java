package com.project.timecapsule;

import com.project.timecapsule.capsule.Capsule;
import com.project.timecapsule.capsule.Location;
import com.project.timecapsule.capsule.policy.CapsulePolicy;
import com.project.timecapsule.capsule.policy.MultiCapsulePolicy;
import com.project.timecapsule.capsule.policy.SingleCapsulePolicy;
import com.project.timecapsule.enums.CapsuleMode;
import com.project.timecapsule.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mockStatic;

@DisplayName("캡슐 생성 테스트")
class CapsuleCreateTest {

    private User singleUser;
    private User multiUser;
    private Location location;
    private CapsulePolicy singlePolicy;

    @BeforeEach
    void beforeEach() {
        singleUser = new User("싱글유저", "password");
        multiUser = new User("멀티유저", "password");
        location = new Location("서울숲", 37.55, 127.04);
        singlePolicy = new SingleCapsulePolicy();
    }

    @Test
    void 싱글_캡슐을_생성할_수_있다() {
        // given
        String title = "싱글 캡슐";
        LocalDateTime openAt = LocalDateTime.now().plusYears(1);
        UUID fixedId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(fixedId);
            Capsule expected = Capsule.create(
                    singleUser.getId(), title, openAt, location, new SingleCapsulePolicy());

            // when
            Capsule actual = singleUser.createCapsule(title, openAt, location, singlePolicy);

            // then
            assertThat(actual).extracting("mode").isEqualTo(CapsuleMode.SINGLE);
            assertThat(actual)
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(expected);
        }
    }

    @Test
    void 멀티_캡슐을_생성할_수_있다() {
        // given
        String title = "멀티 캡슐";
        int maxMembers = 5;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime buryDeadlineAt = now.plusDays(7);
        LocalDateTime openAt = now.plusYears(1);
        UUID fixedId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        CapsulePolicy policy = new MultiCapsulePolicy(maxMembers, buryDeadlineAt);

        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(fixedId);
            Capsule expected = Capsule.create(
                    multiUser.getId(), title, openAt, location,
                    new MultiCapsulePolicy(maxMembers, buryDeadlineAt));

            // when
            Capsule actual = multiUser.createCapsule(title, openAt, location, policy);

            // then
            assertThat(actual).extracting("mode").isEqualTo(CapsuleMode.MULTI);
            assertThat(actual)
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(expected);
        }
    }

    @Test
    void 멀티_캡슐을_만든_생성자가_방장이_된다() {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime buryDeadlineAt = now.plusDays(7);
        LocalDateTime openAt = now.plusYears(1);

        // when
        Capsule capsule = multiUser.createCapsule("멀티 캡슐", openAt, location,
                new MultiCapsulePolicy(5, buryDeadlineAt));

        // then
        assertThat(capsule.isHost(multiUser.getId())).isTrue();
    }

    @Test
    void 캡슐_생성_정책이_없으면_캡슐을_생성할_수_없다() {
        // given
        LocalDateTime openAt = LocalDateTime.now().plusYears(1);

        // when, then
        assertThatThrownBy(() -> singleUser.createCapsule("싱글 캡슐", openAt, location, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"   ", "123456789012345678901234567890123456789012345678901"})
    void 캡슐_제목이_유효하지_않으면_캡슐을_생성할_수_없다(String title) {
        // given
        LocalDateTime openAt = LocalDateTime.now().plusYears(1);

        // when, then
        assertThatThrownBy(() -> singleUser.createCapsule(title, openAt, location, singlePolicy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "12345678901234567890123456789012345678901234567890"})
    void 캡슐_제목이_비어있지_않고_50자_이하이면_캡슐을_생성할_수_있다(String title) {
        // given
        LocalDateTime openAt = LocalDateTime.now().plusYears(1);

        // when
        Capsule capsule = singleUser.createCapsule(title, openAt, location, singlePolicy);

        // then
        assertThat(capsule).isNotNull();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, 0, 11})
    void 캡슐_오픈_시각이_생성_시각_이전이거나_10년_이후라면_캡슐을_생성할_수_없다(Integer year) {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime openAt;

        if (year == null) {
            openAt = null;
        } else {
            openAt = now.plusYears(year);
        }

        // when, then
        assertThatThrownBy(() -> singleUser.createCapsule("싱글 캡슐", openAt, location, singlePolicy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 캡슐_오픈_시각이_생성_시각_이후이고_10년_이내이면_캡슐을_생성할_수_있다() {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime[] validOpenTimes = {now.plusDays(1), now.plusYears(10)};

        for (LocalDateTime openAt : validOpenTimes) {
            // when
            Capsule capsule = singleUser.createCapsule("싱글 캡슐", openAt, location, singlePolicy);

            // then
            assertThat(capsule).isNotNull();
        }
    }

    @Test
    void 묻기_예정_시각이_캡슐_생성_시각과_같거나_과거라면_캡슐을_생성할_수_없다() {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime openAt = now.plusYears(1);
        LocalDateTime[] invalidBuryTimes = {null, now.minusDays(1), now};

        for (LocalDateTime buryDeadlineAt : invalidBuryTimes) {
            // when, then
            assertThatThrownBy(() -> multiUser.createCapsule(
                    "멀티 캡슐", openAt, location, new MultiCapsulePolicy(5, buryDeadlineAt)))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void 묻기_예정_시각이_캡슐_개봉_예정_시각과_같거나_늦으면_캡슐을_생성할_수_없다(int minutes) {
        // given
        LocalDateTime openAt = LocalDateTime.now().plusDays(7);
        LocalDateTime buryDeadlineAt = openAt.plusMinutes(minutes);

        // when, then
        assertThatThrownBy(() -> multiUser.createCapsule(
                "멀티 캡슐", openAt, location, new MultiCapsulePolicy(5, buryDeadlineAt)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 묻기_예정_시각이_생성_시각으로부터_14일을_초과하면_캡슐을_생성할_수_없다() {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime openAt = now.plusYears(1);
        LocalDateTime buryDeadlineAt = now.plusDays(14).plusMinutes(1);

        // when, then
        assertThatThrownBy(() -> multiUser.createCapsule(
                "멀티 캡슐", openAt, location, new MultiCapsulePolicy(5, buryDeadlineAt)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 묻기_예정_시각이_생성_시각_이후_14일_이내이고_개봉_예정_시각_이전이면_캡슐을_생성할_수_있다() {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime openAt = now.plusYears(1);
        LocalDateTime buryDeadlineAt = now.plusDays(14);

        // when
        Capsule capsule = multiUser.createCapsule("멀티 캡슐", openAt, location,
                new MultiCapsulePolicy(5, buryDeadlineAt));

        // then
        assertThat(capsule).isNotNull();
    }

    @ParameterizedTest
    @CsvSource({"서울숲, 37.55, 127.04", ", 33.00, 124.50", ", 38.70, 132.00"})
    void 지도에서_선택한_위치로_장소를_지정할_수_있다(String placeName, double latitude, double longitude) {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime openAt = now.plusYears(1);
        LocalDateTime buryDeadlineAt = now.plusDays(7);
        Location selectedLocation = new Location(placeName, latitude, longitude);
        UUID fixedId = UUID.fromString("00000000-0000-0000-0000-000000000003");

        try (MockedStatic<UUID> mockedUuid = mockStatic(UUID.class)) {
            mockedUuid.when(UUID::randomUUID).thenReturn(fixedId);
            Capsule singleExpected = Capsule.create(singleUser.getId(), "싱글 캡슐", openAt,
                    selectedLocation, new SingleCapsulePolicy());
            Capsule multiExpected = Capsule.create(multiUser.getId(), "멀티 캡슐", openAt,
                    selectedLocation, new MultiCapsulePolicy(5, buryDeadlineAt));

            // when
            Capsule singleActual = singleUser.createCapsule("싱글 캡슐", openAt, selectedLocation,
                    singlePolicy);
            Capsule multiActual = multiUser.createCapsule("멀티 캡슐", openAt, selectedLocation,
                    new MultiCapsulePolicy(5, buryDeadlineAt));

            // then
            assertThat(singleActual)
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(singleExpected);
            assertThat(multiActual)
                    .usingRecursiveComparison()
                    .ignoringFields("createdAt")
                    .isEqualTo(multiExpected);
        }
    }

    @ParameterizedTest
    @CsvSource({"32.99, 127.00", "38.71, 127.00", "37.50, 124.49", "37.50, 132.01"})
    void 국내_지도_범위_밖의_장소로는_캡슐을_생성할_수_없다(double latitude, double longitude) {
        // given
        LocalDateTime now = LocalDateTime.now();

        // when, then
        assertThatThrownBy(() -> singleUser.createCapsule("싱글 캡슐", now.plusYears(1),
                new Location(null, latitude, longitude), singlePolicy))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> multiUser.createCapsule("멀티 캡슐", now.plusYears(1),
                new Location(null, latitude, longitude), new MultiCapsulePolicy(5, now.plusDays(7))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 21})
    void 멀티_캡슐_정원이_2명_미만이거나_20명_초과라면_캡슐을_생성할_수_없다(int maxMembers) {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime buryDeadlineAt = now.plusDays(7);
        LocalDateTime openAt = now.plusYears(1);

        // when, then
        assertThatThrownBy(() -> multiUser.createCapsule(
                "멀티 캡슐", openAt, location, new MultiCapsulePolicy(maxMembers, buryDeadlineAt)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 20})
    void 멀티_캡슐_정원이_2명_이상_20명_이하이면_캡슐을_생성할_수_있다(int maxMembers) {
        // given
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime buryDeadlineAt = now.plusDays(7);
        LocalDateTime openAt = now.plusYears(1);

        // when
        Capsule capsule = multiUser.createCapsule("멀티 캡슐", openAt, location,
                new MultiCapsulePolicy(maxMembers, buryDeadlineAt));

        // then
        assertThat(capsule).isNotNull();
    }

    @Test
    void 이미_묻힌_캡슐은_설정한_내용을_수정할_수_없다() {
    }
}
