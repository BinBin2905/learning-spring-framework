package com.phoebin.springapplicationcontext.events;

import org.springframework.context.ApplicationEvent;

import java.time.Instant;


/**
 * Custom event — phát khi user đăng ký thành công.
 * Cách 1 (truyền thống): extends ApplicationEvent
 */

public class UserRegisteredEvent extends ApplicationEvent {
    private final String userId;
    private final String email;
    private final Instant registeredAt;

    public UserRegisteredEvent(Object source, String userId, String email) {
        super(source);
        this.userId = userId;
        this.email = email;
        this.registeredAt = Instant.now();
    }

    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    public Instant getRegisteredAt() { return registeredAt; }
}
