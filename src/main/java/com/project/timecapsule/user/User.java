package com.project.timecapsule.user;

import com.project.timecapsule.capsule.Capsule;
import com.project.timecapsule.capsule.CapsuleMember;
import com.project.timecapsule.capsule.Location;
import com.project.timecapsule.capsule.policy.CapsulePolicy;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {

    @Getter
    private final UUID id;
    private final String nickname;
    private final String password;

    public User(String nickname, String password) {
        this.id = UUID.randomUUID();
        this.nickname = nickname;
        this.password = password;
    }

    public Capsule createCapsule(String title, LocalDateTime openAt, Location location,
                                 CapsulePolicy policy) {
        return Capsule.create(id, title, openAt, location, policy);
    }

    public CapsuleMember joinCapsule(Capsule capsule) {
        return capsule.join(id);
    }
}
