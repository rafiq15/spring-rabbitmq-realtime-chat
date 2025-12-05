package com.example.chat.config;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String CHAT_EXCHANGE = "chat.topic";
    public static final String USER_QUEUE_PREFIX = "chat.user.";

    @Bean
    public TopicExchange chatExchange() {
        return new TopicExchange(CHAT_EXCHANGE, true, false);
    }

    @Bean
    public Queue inboundQueue() {
        return QueueBuilder.durable("chat.inbound")
                .withArgument("x-dead-letter-exchange", "chat.dlx")
                .build();
    }

    @Bean
    public Binding inboundBinding(Queue inboundQueue, TopicExchange chatExchange) {

        return BindingBuilder.bind(inboundQueue).to(chatExchange).with("user.*");
    }
    
    // Method to create user-specific durable queue
    public static String getUserQueueName(String username) {
        return USER_QUEUE_PREFIX + username;
    }

    @Bean
    public FanoutExchange dlxExchange() {
        return new FanoutExchange("chat.dlx", true, false);
    }

    @Bean
    public Queue dlq() {
        return QueueBuilder.durable("chat.dlq").build();
    }

    @Bean
    public Binding dlqBinding(Queue dlq, FanoutExchange dlxExchange) {
        return BindingBuilder.bind(dlq).to(dlxExchange);
    }

    // JSON converter for RabbitTemplate and listeners
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory cf, Jackson2JsonMessageConverter converter) {
        RabbitTemplate tpl = new RabbitTemplate(cf);
        tpl.setMessageConverter(converter);
        return tpl;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory cf,
                                                                               Jackson2JsonMessageConverter converter) {
        SimpleRabbitListenerContainerFactory f = new SimpleRabbitListenerContainerFactory();
        f.setConnectionFactory(cf);
        f.setMessageConverter(converter);
        return f;
    }
    
    @Bean
    public org.springframework.amqp.rabbit.core.RabbitAdmin rabbitAdmin(ConnectionFactory cf) {
        return new org.springframework.amqp.rabbit.core.RabbitAdmin(cf);
    }
}
