package com.project.timecapsule.capsule.policy;

import com.project.timecapsule.enums.CapsuleMode;

import java.time.LocalDateTime;
import java.util.UUID;

public interface CapsulePolicy {

    CapsuleMode getMode();

    void validateBuryDeadlineAt(LocalDateTime createdAt, LocalDateTime openAt);

    boolean canAddMember(int curMemberCount);

    boolean isHost(UUID createdBy, UUID userId);

    boolean isBuryDeadlineReached(LocalDateTime now);

}
