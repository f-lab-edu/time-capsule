package com.project.timecapsule.capsule.policy;

import com.project.timecapsule.enums.CapsuleMode;
import com.project.timecapsule.enums.ErrorCode;

import java.time.LocalDateTime;
import java.util.UUID;

public final class MultiCapsulePolicy implements CapsulePolicy {

    private static final int MAX_BURY_DEADLINE_DAYS = 14;

    private final int maxMembers;
    private final LocalDateTime buryDeadlineAt;

    public MultiCapsulePolicy(int maxMembers, LocalDateTime buryDeadlineAt) {
        validateMaxMembers(maxMembers);
        if (buryDeadlineAt == null) {
            throw new IllegalArgumentException(ErrorCode.BURY_DEADLINE_AT_REQUIRED.getMessage());
        }

        this.maxMembers = maxMembers;
        this.buryDeadlineAt = buryDeadlineAt;
    }

    @Override
    public CapsuleMode getMode() {
        return CapsuleMode.MULTI;
    }

    @Override
    public void validateBuryDeadlineAt(LocalDateTime createdAt, LocalDateTime openAt) {
        if (!buryDeadlineAt.isAfter(createdAt)) {
            throw new IllegalArgumentException(ErrorCode.BURY_DEADLINE_AT_NOT_IN_FUTURE.getMessage());
        }
        if (buryDeadlineAt.isAfter(createdAt.plusDays(MAX_BURY_DEADLINE_DAYS))) {
            throw new IllegalArgumentException(ErrorCode.BURY_DEADLINE_AT_TOO_FAR_IN_FUTURE.getMessage());
        }
        if (!buryDeadlineAt.isBefore(openAt)) {
            throw new IllegalArgumentException(ErrorCode.BURY_DEADLINE_AT_NOT_BEFORE_OPEN_AT.getMessage());
        }
    }

    @Override
    public boolean canAddMember(int curMemberCount) {
        if (curMemberCount >= maxMembers) {
            return false;
        }
        return true;
    }

    @Override
    public boolean isHost(UUID createdBy, UUID userId) {
        return createdBy.equals(userId);
    }

    private static void validateMaxMembers(int maxMembers) {
        if (maxMembers < 2 || maxMembers > 20) {
            throw new IllegalArgumentException(ErrorCode.MAX_MEMBERS_OUT_OF_RANGE.getMessage());
        }
    }

    @Override
    public boolean isBuryDeadlineReached() {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(buryDeadlineAt)) {
            return false;
        }
        return true;
    }

}
