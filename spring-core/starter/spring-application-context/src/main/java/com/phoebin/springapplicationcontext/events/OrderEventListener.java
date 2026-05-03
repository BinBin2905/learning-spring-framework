package com.phoebin.springapplicationcontext.events;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    @EventListener
    public void updateInventory(OrderPlacedEvent event) {
        System.out.println("[ORDER] Updating inventory for order: " + event.getOrderId());
    }

    @EventListener
    public void sendInvoice(OrderPlacedEvent event) {
        System.out.println("[ORDER] Sending invoice — amount: " + event.getAmount());
    }

    /**
     * Listener với condition: chỉ chạy nếu order > 1000
     * SpEL có thể truy cập properties của event qua tên biến.
     */
    @EventListener(condition = "#event.amount.compareTo(new java.math.BigDecimal('1000')) > 0")
    public void notifyLargeOrder(OrderPlacedEvent event) {
        System.out.println("[ORDER LARGE] LARGE ORDER ALERT — " + event.getAmount());
    }
}