package com.project.timecapsule.capsule;

import com.project.timecapsule.enums.ErrorCode;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

public final class CapsuleContent {

    private final UUID id;
    private final UUID capsuleId;
    private final String body;

    private final LocalDateTime createdAt;
    private final UUID createdBy;
    private LocalDateTime modifiedAt;
    private UUID modifiedBy;
    private boolean isDeleted;
    private LocalDateTime deletedAt;
    private UUID deletedBy;

    public CapsuleContent(UUID capsuleId, UUID createdBy, String body) {
        if (!StringUtils.hasText(body)) {
            throw new IllegalArgumentException(ErrorCode.CONTENT_BODY_REQUIRED.getMessage());
        }

        this.id = UUID.randomUUID();
        this.capsuleId = capsuleId;
        this.body = body;

        this.createdAt = LocalDateTime.now();
        this.createdBy = createdBy;
        this.modifiedAt = null;
        this.modifiedBy = null;
        this.isDeleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
    }

    public static CapsuleContent create(UUID capsuleId, UUID createdBy, String body) {
        return new CapsuleContent(capsuleId, createdBy, body);
    }

}
