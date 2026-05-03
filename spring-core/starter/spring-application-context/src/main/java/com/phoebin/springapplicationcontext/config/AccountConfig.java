package com.phoebin.springapplicationcontext.config;

import com.phoebin.springapplicationcontext.repository.AccountRepository;
import com.phoebin.springapplicationcontext.service.AccountService;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;

@Configuration
public class AccountConfig {

    public AccountConfig() {
        System.out.println("AccountConfig()");
    }

    @Bean
    public AccountService accountService(){
        System.out.println("@Bean AccountService() in AccountConfig()");
        return new AccountService(accountRepository());
    }


    @Bean
    public AccountRepository accountRepository(){
        System.out.println("@Bean AccountRepository() in AccountRepository()");
        return new AccountRepository();
    }

}
