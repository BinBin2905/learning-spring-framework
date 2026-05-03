package com.phoebin.springapplicationcontext.config;

public class ParentConfig {

    public ParentConfig() {
        System.out.println("ParentConfig");
    }

    public ParentConfig(String message) {
        System.out.println(message);
    }
}
