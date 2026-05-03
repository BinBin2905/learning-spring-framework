package com.phoebin.springapplicationcontext.config;

public class ChildConfig2 extends ParentConfig{

//    public ChildConfig2() {
//        System.out.println("ChildConfig2");
//    }

    public ChildConfig2() {
        super("ChildConfig2 extends ParentConfig");
    }
}
