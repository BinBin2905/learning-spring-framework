package com.phoebin.springapplicationcontext.config;

import com.phoebin.springapplicationcontext.service.AccountService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClassPathXmlApplicationContext {

    public ClassPathXmlApplicationContext(){
        System.out.println("ClassPathXmlApplicationContext");
        ApplicationContext context = new org.springframework.context.support.ClassPathXmlApplicationContext("account-bean-config.xml");
        AccountService accountService = context.getBean("accountService", AccountService.class);
        System.out.println("=====================ClassPathXmlApplicationContext========================");

    }
}
