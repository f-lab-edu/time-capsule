package com.project.timecapsule;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("알림 테스트")
class NotificationTest {

    @Test
    void 알림을_생성하면_발송_대기_상태가_된다() {
    }

    @Test
    void 발송_예정_시각이_되면_알림을_발송할_수_있다() {
    }

    @Test
    void 발송_예정_시각_전에는_알림을_발송할_수_없다() {
    }

    @Test
    void 수신자가_캡슐을_열지_않았다면_알림을_다시_발송할_수_있다() {
    }

    @Test
    void 알림을_3번_발송했다면_더_이상_발송하지_않는다() {
    }

    @Test
    void 수신자가_캡슐을_열었다면_알림을_다시_발송하지_않는다() {
    }

    @Test
    void 발송에_실패하면_실패_상태가_된다() {
    }

    @Test
    void 발송에_실패한_알림은_다시_발송할_수_있다() {
    }
}
