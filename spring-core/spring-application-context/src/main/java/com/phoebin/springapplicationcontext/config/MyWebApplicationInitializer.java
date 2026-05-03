//package com.phoebin.springapplicationcontext.config;
//
//import jakarta.servlet.ServletContext;
//import jakarta.servlet.ServletException;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.WebApplicationInitializer;
//import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
//
//public class MyWebApplicationInitializer implements WebApplicationInitializer {
//
//    public void onStartup(ServletContext container) throws ServletException {
//        AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
//        context.register(AccountConfig.class);
//        context.setServletContext(container);
//        System.out.println(context);
//        System.out.println("onStartup MyWebApplicationInitializer");
//        // servlet configuration
//    }
//
//}
