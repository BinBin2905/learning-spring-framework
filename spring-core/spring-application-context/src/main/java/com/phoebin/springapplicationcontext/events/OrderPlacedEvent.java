package com.phoebin.springapplicationcontext.events;


import java.math.BigDecimal;

/**
 * Custom event — phát khi đơn hàng được tạo.
 * Cách 2 (Spring 4.2+): POJO thường, KHÔNG cần extends ApplicationEvent.
 * Spring tự bọc trong PayloadApplicationEvent khi publish.
 */
public class OrderPlacedEvent {

    private final String orderId;
    private final String customerId;
    private final BigDecimal amount;

    public OrderPlacedEvent(String orderId, String customerId, BigDecimal amount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.amount = amount;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getAmount() { return amount; }
}
