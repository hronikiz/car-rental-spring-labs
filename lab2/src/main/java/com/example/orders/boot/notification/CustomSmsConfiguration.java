package com.example.orders.boot.notification;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("sms")
public class CustomSmsConfiguration {
    @Bean
    SmsClient smsClient() {
        return (phone, message) -> System.out.println("SMS -> " + phone + ": " + message);
    }
}
