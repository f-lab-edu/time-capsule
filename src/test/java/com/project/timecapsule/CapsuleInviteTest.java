package com.project.timecapsule;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("캡슐 초대 테스트")
class CapsuleInviteTest {

    @Test
    void 멀티_캡슐_방장은_초대_코드를_발급할_수_있다() {
    }

    @Test
    void 방장이_아닌_참여자는_초대_코드를_발급할_수_없다() {
    }

    @Test
    void 싱글_캡슐은_초대_코드를_발급할_수_없다() {
    }

    @Test
    void 초대_코드는_발급할_때마다_새로_생성된다() {
    }

    @Test
    void 묻기_예정_시각이_지난_캡슐은_초대_코드를_발급할_수_없다() {
    }

    @Test
    void 작성_단계가_아닌_캡슐은_초대_코드를_발급할_수_없다() {
    }

    @Test
    void 묻기_예정_시각과_현재_시각이_같으면_초대_코드를_발급할_수_없다() {
    }

    @Test
    void 초대_코드의_만료_시각은_캡슐의_묻기_예정_시각이다() {
    }
}
