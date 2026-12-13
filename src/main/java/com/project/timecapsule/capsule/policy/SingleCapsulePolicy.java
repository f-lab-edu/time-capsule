package com.project.timecapsule.capsule.policy;

import com.project.timecapsule.enums.CapsuleMode;

import java.time.LocalDateTime;
import java.util.UUID;

public final class SingleCapsulePolicy implements CapsulePolicy {

    @Override
    public CapsuleMode getMode() {
        return CapsuleMode.SINGLE;
    }

    @Override
    public void validateBuryDeadlineAt(LocalDateTime createdAt, LocalDateTime openAt) {
    }

    @Override
    public UUID initialMemberId(UUID createdBy) {
        return null;
    }

    @Override
    public boolean canJoin(int curMemberCount) {
        return false;
    }

    @Override
    public boolean isHost(UUID createdBy, UUID userId) {
        return false;
    }

}
