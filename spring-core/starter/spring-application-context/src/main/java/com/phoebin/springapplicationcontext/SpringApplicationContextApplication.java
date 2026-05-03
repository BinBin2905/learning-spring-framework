package com.phoebin.springapplicationcontext;

import com.phoebin.springapplicationcontext.service.AccountService;
import com.phoebin.springapplicationcontext.service.OrderService;
import com.phoebin.springapplicationcontext.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

import java.math.BigDecimal;
import java.util.Locale;

@SpringBootApplication
@EnableAsync
public class SpringApplicationContextApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringApplicationContextApplication.class, args);
    }

    @Bean
    public CommandLineRunner eventApplicationDemo(UserService userService, OrderService orderService) {
        return args -> {
            System.out.println("\n========== DEMO USER REGISTRATION ==========");
            userService.register("alice@example.com");

            Thread.sleep(500);  // chờ async listener chạy

            System.out.println("\n========== DEMO VIP USER ==========");
            userService.register("ceo@vip.com");

            Thread.sleep(500);

            System.out.println("\n========== DEMO SMALL ORDER ==========");
            orderService.placeOrder("CUST-001", new BigDecimal("99.50"));

            System.out.println("\n========== DEMO LARGE ORDER ==========");
            orderService.placeOrder("CUST-002", new BigDecimal("5000.00"));

            Thread.sleep(3000);  // chờ async listener
        };
    }

    @Bean
    public CommandLineRunner demo(AccountService accountService) {
        return args -> {
            System.out.println("=== ACCOUNT NAME (3 ngôn ngữ) ===");
            System.out.println("EN: " + accountService.getAccountName(Locale.ENGLISH));
            System.out.println("VI: " + accountService.getAccountName(new Locale("vi")));
//            System.out.println("JA: " + accountService.getAccountName(Locale.JAPANESE));

            System.out.println("\n=== GREETING với placeholder ===");
            System.out.println("EN: " + accountService.greet("Alice", 5, Locale.ENGLISH));
            System.out.println("VI: " + accountService.greet("Alice", 5, new Locale("vi")));
//            System.out.println("JA: " + accountService.greet("Alice", 5, Locale.JAPANESE));

            System.out.println("\n=== BALANCE với format tiền tệ ===");
            BigDecimal balance = new BigDecimal("1234567.89");
            System.out.println("US:  " + accountService.formatBalance(balance, Locale.US));
            System.out.println("VN:  " + accountService.formatBalance(balance, new Locale("vi", "VN")));
//            System.out.println("JP:  " + accountService.formatBalance(balance, Locale.JAPAN));

            System.out.println("\n=== KHÔNG TỒN TẠI key — dùng default ===");
            System.out.println(accountService.getMessageWithDefault("non.existent.key", Locale.ENGLISH));
        };

    }
}