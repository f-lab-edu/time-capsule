package com.project.timecapsule.capsule.policy;

import com.project.timecapsule.enums.CapsuleMode;

import java.time.LocalDateTime;
import java.util.UUID;

public final class SingleCapsulePolicy implements CapsulePolicy {

    private static final int MAX_MEMBERS = 1;

    @Override
    public CapsuleMode getMode() {
        return CapsuleMode.SINGLE;
    }

    @Override
    public void validateBuryDeadlineAt(LocalDateTime createdAt, LocalDateTime openAt) {
    }

    @Override
    public boolean canAddMember(int curMemberCount) {
        if (curMemberCount >= MAX_MEMBERS) {
            return false;
        }
        return true;
    }

    @Override
    public boolean isHost(UUID createdBy, UUID userId) {
        return false;
    }

    @Override
    public boolean isBuryDeadlineReached(LocalDateTime now) {
        return false;
    }

}
