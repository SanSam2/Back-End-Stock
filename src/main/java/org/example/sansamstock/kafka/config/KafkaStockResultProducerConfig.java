package org.example.sansamstock.kafka.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.example.sansamstock.global.event.StockDecreaseResultEvent;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.Map;

import static org.example.sansamstock.kafka.topic.KafkaTopics.STOCK_DECREASE_RESULT;

@Configuration
public class KafkaStockResultProducerConfig {

    @Bean
    public ProducerFactory<String, StockDecreaseResultEvent> resultProducerFactory(KafkaProperties props) {
        Map<String, Object> conf = props.buildProducerProperties();
        conf.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                org.apache.kafka.common.serialization.StringSerializer.class);
        conf.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        // 타입 헤더를 넣어두면 컨슈머/툴링이 안전
        conf.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, true);
        return new DefaultKafkaProducerFactory<>(conf);
    }

    @Bean(name = "resultKafkaTemplate")
    public KafkaTemplate<String, StockDecreaseResultEvent> resultKafkaTemplate(
            ProducerFactory<String, StockDecreaseResultEvent> pf) {
        return new KafkaTemplate<>(pf);
    }

    // 결과 토픽(확정/거절)
    @Bean
    public NewTopic stockDecreaseResultTopic(){
        return TopicBuilder.name(STOCK_DECREASE_RESULT)
                .partitions(12)
                .replicas(1)
                .config("cleanup.policy", "compact")
                .config("min.cleanable.dirty.ratio", "0.1")
                .build();
    }
}
