package com.phoebin.springapplicationcontext.service;

import com.phoebin.springapplicationcontext.events.OrderPlacedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderService {

    private final ApplicationEventPublisher eventPublisher;

    public OrderService(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void placeOrder(String customerId, BigDecimal amount) {
        String orderId = UUID.randomUUID().toString();
        System.out.println("\n>> Placing order: " + orderId);

        // POJO event — Spring tự bọc trong PayloadApplicationEvent
        eventPublisher.publishEvent(new OrderPlacedEvent(orderId, customerId, amount));
    }
}