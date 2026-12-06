package com.example.orders.boot.notification;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.ObjectProvider;

@AutoConfiguration
public class NotificationAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(SmsClient.class)
    SmsClient consoleSmsClient() {
        return (phone, message) -> System.out.println("CONSOLE -> " + phone + ": " + message);
    }

    @Bean
    @ConditionalOnMissingBean(NotificationSender.class)
    NotificationSender notificationSender(ObjectProvider<SmsClient> clients) {
        SmsClient client = clients.getIfAvailable();
        if (client == null)
            return (to, msg) -> System.out.println("CONSOLE -> " + to + ": " + msg);
        return (to, msg) -> client.send(to, msg);
    }
}
