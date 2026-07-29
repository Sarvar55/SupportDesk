package com.codems.supportdesk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SupportdeskApplication {

    public static void main(String[] args) {
        SpringApplication.run(SupportdeskApplication.class, args);
    }

}
