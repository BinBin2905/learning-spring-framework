package com.phoebin.springapplicationcontext.events;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class BuiltInEventListener {

    /**
     * Phát khi context được refresh xong (tất cả bean đã được tạo và init).
     * Gọi khi: app khởi động, hoặc khi context.refresh() được gọi lại.
     */
    @EventListener
    public void onContextRefreshed(ContextRefreshedEvent event) {
        System.out.println("[BUILT-IN] Context refreshed at: " + event.getTimestamp());
        System.out.println("[BUILT-IN] Bean count: "
                + event.getApplicationContext().getBeanDefinitionCount());
    }

    /**
     * Phát khi Spring Boot vừa khởi động xong, sau khi context refresh,
     * trước khi chạy CommandLineRunner / ApplicationRunner.
     */
    @EventListener
    public void onApplicationStarted(ApplicationStartedEvent event) {
        System.out.println("[BUILT-IN] Application STARTED");
    }

    /**
     * Phát khi app sẵn sàng nhận request (sau ApplicationStartedEvent
     * và sau khi runners chạy xong).
     */
    @EventListener
    public void onApplicationReady(ApplicationReadyEvent event) {
        System.out.println("[BUILT-IN] Application READY to serve requests");
    }

    /**
     * Phát khi context bị đóng (app shutdown).
     */
    @EventListener
    public void onContextClosed(ContextClosedEvent event) {
        System.out.println("[BUILT-IN] Context closed — cleaning up");
    }

}
