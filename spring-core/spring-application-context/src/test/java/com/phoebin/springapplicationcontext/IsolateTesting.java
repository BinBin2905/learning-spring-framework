package com.phoebin.springapplicationcontext;

import com.phoebin.springapplicationcontext.config.ModuleConfig1;
import com.phoebin.springapplicationcontext.config.ModuleConfig2;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
public class IsolateTesting {
    @SpringJUnitConfig(classes = ModuleConfig1.class)
    public static class Module1Tests {

        @Autowired
        ApplicationContext context;

        @Test
        public void contextLoads() {
            assertThat(context).isNotNull();
        }

        @Test
        public void hasExpectedBeans() {
            assertThat(context.getBeanDefinitionCount()).isGreaterThan(0);
            // assertThat(context.containsBean("userService")).isTrue();
        }
    }

    @SpringJUnitConfig(classes = ModuleConfig2.class)
    public static class Module2Tests {

        @Autowired
        ApplicationContext context;

        @Test
        public void contextLoads() {
            assertThat(context).isNotNull();
        }
    }

}

