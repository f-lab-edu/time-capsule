package com.project.timecapsule.capsule;

import com.project.timecapsule.enums.CapsuleMemberRole;
import com.project.timecapsule.enums.CapsuleMode;
import com.project.timecapsule.enums.CapsuleStatus;
import com.project.timecapsule.enums.ErrorCode;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public abstract class Capsule {

    private final UUID id;
    private final String title;
    private final CapsuleMode mode;
    private final int maxMembers;
    private CapsuleStatus status;
    private final LocalDateTime openAt;

    private final Location location;

    private final LocalDateTime createdAt;
    private final UUID createdBy;
    private LocalDateTime modifiedAt;
    private UUID modifiedBy;
    private boolean isDeleted;
    private LocalDateTime deletedAt;
    private UUID deletedBy;

    private final Set<UUID> memberIds = new HashSet<>();

    Capsule(UUID createdBy, String title, CapsuleMode mode, int maxMembers,
            LocalDateTime openAt, Location location) {
        LocalDateTime createdAt = LocalDateTime.now();

        //검증
        validateTitle(title);
        validateOpenAt(openAt, createdAt);

        this.id = UUID.randomUUID();
        this.title = title;
        this.mode = mode;
        this.maxMembers = maxMembers;
        this.status = CapsuleStatus.DRAFT;
        this.openAt = openAt;
        this.location = location;

        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.modifiedAt = null;
        this.modifiedBy = null;
        this.isDeleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
    }

    public static Capsule single(UUID createdBy, String title, LocalDateTime openAt, Location location) {
        return new SingleCapsule(createdBy, title, openAt, location);
    }

    public static Capsule multi(UUID createdBy, String title, LocalDateTime openAt, Location location,
                                int maxMembers, LocalDateTime buryDeadlineAt) {
        return new MultiCapsule(createdBy, title, openAt, location, maxMembers, buryDeadlineAt);
    }

    private static void validateTitle(String title) {
        if (!StringUtils.hasText(title)) {
            throw new IllegalArgumentException(ErrorCode.TITLE_REQUIRED.getMessage());
        }
        if (title.length() > 50) {
            throw new IllegalArgumentException(ErrorCode.TITLE_TOO_LONG.getMessage());
        }
    }

    private static void validateOpenAt(LocalDateTime openAt, LocalDateTime createdAt) {
        if (openAt == null) {
            throw new IllegalArgumentException(ErrorCode.OPEN_AT_REQUIRED.getMessage());
        }
        if (!openAt.isAfter(createdAt)) {
            throw new IllegalArgumentException(ErrorCode.OPEN_AT_NOT_IN_FUTURE.getMessage());
        }
        if (openAt.isAfter(createdAt.plusYears(10))) {
            throw new IllegalArgumentException(ErrorCode.OPEN_AT_TOO_FAR_IN_FUTURE.getMessage());
        }
    }

    LocalDateTime getCreatedAt() {
        return createdAt;
    }

    protected CapsuleMember registerMember(UUID userId, CapsuleMemberRole role) {
        //같은 유저가 이미 등록되어있는지 확인
        if (memberIds.contains(userId)) {
            throw new IllegalStateException(ErrorCode.ALREADY_CAPSULE_MEMBER.getMessage());
        }

        //캡슐 정원 확인
        if (memberIds.size() >= maxMembers) {
            throw new IllegalStateException(ErrorCode.CAPSULE_IS_FULL.getMessage());
        }

        CapsuleMember member = CapsuleMember.create(id, userId, role);
        memberIds.add(userId);
        return member;
    }

    boolean isCreatedBy(UUID userId) {
        return createdBy.equals(userId);
    }


    public boolean isHost(UUID userId) {
        return false;
    }

}
