package com.project.timecapsule.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // 캡슐 정책
    CAPSULE_POLICY_REQUIRED(HttpStatus.BAD_REQUEST, "캡슐 생성 정책은 필수입니다."),

    // 캡슐 제목
    TITLE_REQUIRED(HttpStatus.BAD_REQUEST, "캡슐 제목은 필수입니다."),
    TITLE_TOO_LONG(HttpStatus.BAD_REQUEST, "캡슐 제목은 50자 이하여야 합니다."),

    // 캡슐 오픈 시각
    OPEN_AT_REQUIRED(HttpStatus.BAD_REQUEST, "캡슐 오픈 시각을 입력해야 합니다."),
    OPEN_AT_NOT_IN_FUTURE(HttpStatus.BAD_REQUEST, "캡슐 오픈 시각은 캡슐 생성 시각보다 미래여야 합니다."),
    OPEN_AT_TOO_FAR_IN_FUTURE(HttpStatus.BAD_REQUEST, "캡슐 오픈 시각은 캡슐 생성 시각으로부터 10년 이내여야 합니다."),

    // 멀티 캡슐 정원
    MAX_MEMBERS_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "멀티 캡슐 정원은 방장을 포함해 2명 이상 20명 이하여야 합니다."),
    CAPSULE_IS_FULL(HttpStatus.CONFLICT, "캡슐 정원이 가득 찼습니다."),

    // 캡슐 멤버 및 참여
    ALREADY_CAPSULE_MEMBER(HttpStatus.CONFLICT, "이미 캡슐에 등록된 사용자입니다."),
    JOIN_NOT_AVAILABLE(HttpStatus.CONFLICT, "작성 단계이고 묻기 예정 시각 전인 멀티 캡슐에만 참여할 수 있습니다."),

    // 묻기 예정 시각
    BURY_DEADLINE_AT_REQUIRED(HttpStatus.BAD_REQUEST, "묻기 예정 시각을 입력해야 합니다."),
    BURY_DEADLINE_AT_NOT_IN_FUTURE(HttpStatus.BAD_REQUEST, "묻기 예정 시각은 캡슐 생성 시각보다 미래여야 합니다."),
    BURY_DEADLINE_AT_TOO_FAR_IN_FUTURE(HttpStatus.BAD_REQUEST, "묻기 예정 시각은 캡슐 생성 시각으로부터 14일 이내여야 합니다."),
    BURY_DEADLINE_AT_NOT_BEFORE_OPEN_AT(HttpStatus.BAD_REQUEST, "묻기 예정 시각은 캡슐 오픈 시각보다 앞서야 합니다."),

    // 캡슐 장소
    LOCATION_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "장소는 국내 지도 선택 범위 내에서 지정해야 합니다."),

    // 캡슐 컨텐츠
    NOT_CAPSULE_MEMBER(HttpStatus.FORBIDDEN, "캡슐 멤버만 컨텐츠를 작성할 수 있습니다."),
    CAPSULE_NOT_WRITABLE(HttpStatus.CONFLICT, "작성 중인 캡슐에만 컨텐츠를 추가할 수 있습니다."),
    CAPSULE_WRITE_DEADLINE_PASSED(HttpStatus.CONFLICT, "묻기 예정 시각이 지난 캡슐에는 컨텐츠를 작성할 수 없습니다."),
    CONTENT_BODY_REQUIRED(HttpStatus.BAD_REQUEST, "컨텐츠 내용은 필수입니다."),

    // 담기 완료
    CONTENTS_COMPLETED_NOT_WRITABLE(HttpStatus.CONFLICT, "이미 담기를 완료하여 컨텐츠를 작성할 수 없습니다."),
    CONTENTS_COMPLETION_NOT_MEMBER(HttpStatus.FORBIDDEN, "캡슐 멤버만 담기 완료를 표시하거나 취소할 수 있습니다."),

    // 캡슐 개봉
    CAPSULE_NOT_OPENABLE(HttpStatus.CONFLICT, "묻힌 캡슐은 개봉 시각 이후에만 열 수 있습니다."),
    CONTENTS_VIEW_NOT_MEMBER(HttpStatus.FORBIDDEN, "캡슐 멤버만 컨텐츠를 열람할 수 있습니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }
}
