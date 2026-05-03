package com.phoebin.springapplicationcontext.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.nio.charset.StandardCharsets;

@Configuration
public class MessageConfig {

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource source = new ReloadableResourceBundleMessageSource();

        // Đường dẫn classpath đến properties file (KHÔNG có .properties)
        source.setBasename("classpath:messages/messages");

        // Encoding cho file properties
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());

        // Locale fallback khi không tìm thấy locale của user
        source.setFallbackToSystemLocale(false);

        // Cache reload mỗi 10 giây (-1 = cache mãi mãi, 0 = không cache)
        source.setCacheSeconds(10);

        // Nếu không tìm thấy key, trả về chính key đó thay vì throw exception
        source.setUseCodeAsDefaultMessage(true);

        return source;
    }
}