package com.phoebin.springapplicationcontext;

import com.phoebin.springapplicationcontext.config.*;
import com.phoebin.springapplicationcontext.service.AccountService;
import com.phoebin.springapplicationcontext.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.math.BigDecimal;
import java.util.Locale;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class SpringApplicationContextApplicationTests {

    @Autowired
    private AccountService accountService;

    @Test
    void contextLoads() {
        System.out.println("contextLoads");
    }

    @Test
    void checkApplicationContext() {
        System.out.println("checkApplicationContext");
        ApplicationContext context =  new ClassPathXmlApplicationContext("user-bean-config.xml");
        UserService userService = context.getBean(UserService.class);
        assertNotNull(userService, "userService should not be null");
    }

    @Test
    void annotationConfigApplicationContext(){
        System.out.println("annotationConfigApplicationContext");
        ApplicationContext context = new AnnotationConfigApplicationContext(AccountConfig.class);
        AccountService accountService = context.getBean(AccountService.class);
        assertNotNull(accountService, "accountService should not be null");
    }

    @Test
    void modularApplication(){
        System.out.println("modularApplication");
        ApplicationContext module1 = new AnnotationConfigApplicationContext(ModuleConfig1.class);
        ApplicationContext module2 = new AnnotationConfigApplicationContext(ModuleConfig2.class);
        assertNotNull(module1, "module1 should not be null");
        assertNotNull(module2, "module2 should not be null");

    }

    @Test
    void hierarchyApplication(){
        System.out.println("hierarchyApplication");
        ApplicationContext parentContext =  new AnnotationConfigApplicationContext(ParentConfig.class);

        AnnotationConfigApplicationContext childContext = new AnnotationConfigApplicationContext();
        childContext.setParent(parentContext);
        childContext.register(ChildConfig1.class);
        childContext.refresh();

        AnnotationConfigApplicationContext childContext1 = new AnnotationConfigApplicationContext();
        childContext1.setParent(parentContext);
        childContext1.register(ChildConfig2.class);
        childContext1.refresh();
    }



    @Test
    void shouldReturnEnglishMessage() {
        String message = accountService.getAccountName(Locale.ENGLISH);
        assertThat(message).isEqualTo("Test Account");
    }

    @Test
    void shouldReturnVietnameseMessage() {
        String message = accountService.getAccountName(new Locale("vi"));
        assertThat(message).isEqualTo("Tài khoản thử nghiệm");
    }

    @Test
    void shouldFormatPlaceholders() {
        String message = accountService.greet("Bob", 3, Locale.ENGLISH);
        assertThat(message).isEqualTo("Hello, Bob! You have 3 new messages.");
    }

    @Test
    void shouldFormatCurrencyByLocale() {
        String usBalance = accountService.formatBalance(new BigDecimal("100.50"), Locale.US);
        assertThat(usBalance).contains("$");

        String vnBalance = accountService.formatBalance(new BigDecimal("100.50"), new Locale("vi", "VN"));
        assertThat(vnBalance).contains("₫");
    }

    @Test
    void shouldFallbackToDefaultLocale() {
        // Locale không có file → dùng messages.properties (default)
        String message = accountService.getAccountName(Locale.FRENCH);
        assertThat(message).isEqualTo("Default Account");
    }

    @Test
    void shouldUseDefaultMessageWhenKeyMissing() {
        String result = accountService.getMessageWithDefault("missing.key", Locale.ENGLISH);
        assertThat(result).isEqualTo("Default fallback message");
    }
}
