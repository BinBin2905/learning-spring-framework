package com.phoebin.springapplicationcontext.service;

import com.phoebin.springapplicationcontext.events.UserRegisteredEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {
    private final ApplicationEventPublisher eventPublisher;

    // Constructor injection
    public UserService(ApplicationEventPublisher eventPublisher) {
        System.out.println("UserService");
        this.eventPublisher = eventPublisher;
    }

    public void register(String email) {
        // 1. Logic chính: tạo user
        String userId = UUID.randomUUID().toString();
        System.out.println("\n>> Registering user: " + email + " (id=" + userId + ")");

        // 2. Publish event — các listener sẽ tự xử lý
        UserRegisteredEvent event = new UserRegisteredEvent(this, userId, email);
        eventPublisher.publishEvent(event);
    }

}
