package org.example.sansamstock.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;

import static org.example.sansamstock.rabbitmq.RabbitNames.*;


@Configuration
public class RabbitConfig {

    @Bean
    TopicExchange stockExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    TopicExchange dlx() {
        return new TopicExchange(DLX, true, false);
    }

    @Bean
    Queue requestQueue(){
        return QueueBuilder.durable(Q_REQ)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", RK_REQ_DEAD)
                .build();
    }

    @Bean
    Queue requestDlq(){
        return QueueBuilder.durable(Q_REQ_DLQ).build();
    }

    @Bean
    Binding bindReq(TopicExchange stockExchange, Queue requestQueue) {
        return BindingBuilder.bind(requestQueue).to(stockExchange).with(RK_REQ);
    }
    @Bean
    Binding bindDLQ(TopicExchange dlx, Queue requestDlq) {
        return BindingBuilder.bind(requestDlq).to(dlx).with(RK_REQ_DEAD);
    }

    @Bean
    MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory cf, MessageConverter converter) {
        RabbitTemplate t = new RabbitTemplate(cf);
        t.setMessageConverter(converter);
        t.setMandatory(true);
        t.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                System.err.println("RabbitMQ message not delivered. Cause: " + cause);
            }
        });
        t.setReturnsCallback(returnedMessage -> {
            System.err.println("RabbitMQ message not routed. Message: " + returnedMessage);
        });

        t.setRetryTemplate(RetryTemplate.builder().maxAttempts(3).
                exponentialBackoff(100,2.0,2000).build());
        return t;
    }

    @Bean
    Queue incReqQ(){
        return QueueBuilder.durable(Q_INC_REQ)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", RK_INC_REQ_DEAD)
                .build();
    }

    @Bean
    Queue incReqDLQ(){
        return QueueBuilder.durable(Q_INC_REQ_DLQ).build();
    }

    @Bean
    Binding bindIncReq(TopicExchange stockExchange, Queue incReqQ) {
        return BindingBuilder.bind(incReqQ()).to(stockExchange()).with(RK_INC_REQ);
    }

    @Bean
    Binding bindIncReqDLQ(){
        return BindingBuilder.bind(incReqDLQ()).to(dlx()).with(RK_INC_REQ_DEAD);
    }


}
