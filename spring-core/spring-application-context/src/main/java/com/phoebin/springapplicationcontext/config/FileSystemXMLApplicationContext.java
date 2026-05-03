package com.phoebin.springapplicationcontext.config;

import com.phoebin.springapplicationcontext.service.AccountService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.FileSystemXmlApplicationContext;

@Configuration
public class FileSystemXMLApplicationContext {

    public FileSystemXMLApplicationContext() {
        System.out.println("ClassPathXmlApplicationContext");
        String path = "./src/main/resources/account-bean-config.xml";
        ApplicationContext context = new FileSystemXmlApplicationContext(path);
        AccountService accountService = context.getBean("accountService", AccountService.class);
        System.out.println("==================ClassPathXmlApplicationContext======================");

    }


}
