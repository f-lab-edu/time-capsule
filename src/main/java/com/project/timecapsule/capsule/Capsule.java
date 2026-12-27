package com.project.timecapsule.capsule;

import com.project.timecapsule.capsule.policy.CapsulePolicy;
import com.project.timecapsule.enums.CapsuleMemberRole;
import com.project.timecapsule.enums.CapsuleMode;
import com.project.timecapsule.enums.CapsuleStatus;
import com.project.timecapsule.enums.ErrorCode;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Capsule {

    private final UUID id;
    private final String title;
    private final CapsuleMode mode;
    private final CapsulePolicy policy;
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

    //key: memberId, value: 캡슐 담기 완료 여부
    private final Map<UUID, Boolean> members = new HashMap<>();
    private final List<CapsuleContent> contents = new ArrayList<>();

    public Capsule(UUID createdBy, String title, LocalDateTime openAt, Location location,
                   CapsulePolicy policy) {
        LocalDateTime createdAt = LocalDateTime.now();

        if (policy == null) {
            throw new IllegalArgumentException(ErrorCode.CAPSULE_POLICY_REQUIRED.getMessage());
        }
        validateTitle(title);
        validateOpenAt(openAt, createdAt);
        policy.validateBuryDeadlineAt(createdAt, openAt);

        this.id = UUID.randomUUID();
        this.title = title;
        this.mode = policy.getMode();
        this.policy = policy;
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

        //캡슐 멤버 등록
        registerMember(createdBy, CapsuleMemberRole.CREATOR);
    }

    public static Capsule create(UUID createdBy, String title, LocalDateTime openAt, Location location,
                                 CapsulePolicy policy) {
        return new Capsule(createdBy, title, openAt, location, policy);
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

    protected CapsuleMember registerMember(UUID userId, CapsuleMemberRole role) {
        //같은 유저가 이미 등록되어있는지 확인
        if (members.containsKey(userId)) {
            throw new IllegalStateException(ErrorCode.ALREADY_CAPSULE_MEMBER.getMessage());
        }

        //캡슐 정원 확인
        if (!policy.canAddMember(members.size())) {
            throw new IllegalStateException(ErrorCode.CAPSULE_IS_FULL.getMessage());
        }

        CapsuleMember member = CapsuleMember.create(id, userId, role);
        members.put(userId, false);
        return member;
    }

    public void addContent(UUID userId, String body) {
        validateCanWriteContent(userId);
        CapsuleContent content = CapsuleContent.create(id, userId, body);
        contents.add(content);
    }

    private void validateCanWriteContent(UUID userId) {
        //유저 확인
        if (!members.containsKey(userId)) {
            throw new IllegalStateException(ErrorCode.NOT_CAPSULE_MEMBER.getMessage());
        }

        //캡슐 상태 확인
        if (status != CapsuleStatus.DRAFT) {
            throw new IllegalStateException(ErrorCode.CAPSULE_NOT_WRITABLE.getMessage());
        }

        //묻기 예정 시각 도달 여부 확인
        if (policy.isBuryDeadlineReached(LocalDateTime.now())) {
            throw new IllegalStateException(ErrorCode.CAPSULE_WRITE_DEADLINE_PASSED.getMessage());
        }

        //담기 완료 여부 확인
        if (members.get(userId)) {
            throw new IllegalStateException(ErrorCode.CONTENTS_COMPLETED_NOT_WRITABLE.getMessage());
        }
    }

    public boolean isHost(UUID userId) {
        return policy.isHost(createdBy, userId);
    }

    public CapsuleMember join(UUID userId) {
        if (mode != CapsuleMode.MULTI || status != CapsuleStatus.DRAFT
                || policy.isBuryDeadlineReached(LocalDateTime.now())) {
            throw new IllegalStateException(ErrorCode.JOIN_NOT_AVAILABLE.getMessage());
        }

        return registerMember(userId, CapsuleMemberRole.PARTICIPANT);
    }

    public void completeContents(UUID userId) {
        //유저 확인
        if (!members.containsKey(userId)) {
            throw new IllegalStateException(ErrorCode.CONTENTS_COMPLETION_NOT_MEMBER.getMessage());
        }

        members.put(userId, true);
    }

    public void cancelContentsCompletion(UUID userId) {
        //유저 확인
        if (!members.containsKey(userId)) {
            throw new IllegalStateException(ErrorCode.CONTENTS_COMPLETION_NOT_MEMBER.getMessage());
        }

        members.put(userId, false);
    }

    public void open(LocalDateTime now) {

        if (status == CapsuleStatus.OPENED) {
            return;
        }

        //개봉 가능 여부 확인
        if (!isOpenable(now)) {
            throw new IllegalStateException(ErrorCode.CAPSULE_NOT_OPENABLE.getMessage());
        }

        status = CapsuleStatus.OPENED;
    }

    public List<CapsuleContent> getContents(UUID userId, LocalDateTime now) {

        if (!members.containsKey(userId)) {
            throw new IllegalStateException(ErrorCode.CONTENTS_VIEW_NOT_MEMBER.getMessage());
        }

        //개봉 가능 여부 확인
        if (!isOpenable(now)) {
            throw new IllegalStateException(ErrorCode.CAPSULE_NOT_OPENABLE.getMessage());
        }

        return contents;
    }

    private boolean isOpenable(LocalDateTime now) {
        //캡슐 상태 확인
        if (status != CapsuleStatus.BURIED && status != CapsuleStatus.OPENED) {
            return false;
        }

        //개봉 시각 도달 여부 확인
        if (now.isBefore(openAt)) {
            return false;
        }

        return true;
    }

}
