package com.phoebin.springapplicationcontext.events;

import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class UserEventListener {

    /**
     * Listener 1 — gửi welcome email.
     * @Order(1) → chạy TRƯỚC các listener khác cùng event.
     */
    @EventListener
    @Order(1)
    public void sendWelcomeEmail(UserRegisteredEvent event) {
        System.out.println("[LISTENER 1] Sending welcome email to: " + event.getEmail());
    }

    /**
     * Listener 2 — log analytics.
     * @Order(2) → chạy SAU listener trên.
     */
    @EventListener
    @Order(2)
    public void logAnalytics(UserRegisteredEvent event) {
        System.out.println("[LISTENER 2] Logging analytics for user: " + event.getUserId());
    }

    /**
     * Listener 3 — gọi API external (chậm), chạy ASYNC ở thread riêng.
     * Cần @EnableAsync trong main class.
     */
    @Async
    @EventListener
    public void notifyExternalSystem(UserRegisteredEvent event) {
        try {
            Thread.sleep(2000);  // giả lập gọi API chậm 2s
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[LISTENER 3 ASYNC] External system notified for: "
                + event.getEmail() + " (thread: " + Thread.currentThread().getName() + ")");
    }

    /**
     * Listener 4 — chạy có ĐIỀU KIỆN.
     * Chỉ chạy khi email kết thúc bằng "@vip.com"
     */
    @EventListener(condition = "#event.email.endsWith('@vip.com')")
    public void handleVipUser(UserRegisteredEvent event) {
        System.out.println("[LISTENER 4 VIP] Special treatment for VIP: " + event.getEmail());
    }
}