package com.foodzie.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodzie.realtime.RedisRealtimeSubscriber;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisRealtimeConfig {
    @Bean
    ObjectMapper foodzieObjectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Bean
    RedisMessageListenerContainer realtimeListenerContainer(
            RedisConnectionFactory connectionFactory, RedisRealtimeSubscriber subscriber) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(subscriber, new ChannelTopic("foodzie:realtime:v1"));
        return container;
    }
}