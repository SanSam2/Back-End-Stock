package org.example.sansamstock.kafka.config;


import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.LongSerializer;
import org.example.sansamstock.global.event.StockDecreaseRequestedEvent;
import org.example.sansamstock.kafka.topic.KafkaTopics;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Map;

import static org.example.sansamstock.kafka.topic.KafkaTopics.*;


@Configuration
@RequiredArgsConstructor
public class KafkaConsumerConfig {

    // DLT 전송용 ProducerFactory / Template (요청 토픽: key=Long, value=JSON)
    @Bean
    public ProducerFactory<Object, Object> dltProducerFactory(KafkaProperties props) {
        Map<String, Object> conf = props.buildProducerProperties();
        conf.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, LongSerializer.class);
        conf.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        // 다양한 이벤트 클래스 직렬화 안전
        conf.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, true);
        return new DefaultKafkaProducerFactory<>(conf);
    }

    @Bean(name = "dltKafkaTemplate")
    public KafkaTemplate<Object, Object> dltKafkaTemplate(ProducerFactory<Object, Object> dltProducerFactory) {
        return new KafkaTemplate<>(dltProducerFactory);
    }

    // DeadLetterPublishingRecoverer: 원본토픽 + ".dlt"로 보냄
    @Bean
    public DeadLetterPublishingRecoverer dltRecoverer(KafkaTemplate<Object, Object> dltKafkaTemplate) {
        return new DeadLetterPublishingRecoverer(
                dltKafkaTemplate,
                (rec, ex) -> new TopicPartition(rec.topic() + ".dlt", rec.partition())
        );
    }

    @Bean
    public DefaultErrorHandler errorHandler(DeadLetterPublishingRecoverer recoverer) {
        return new DefaultErrorHandler(recoverer, new FixedBackOff(0L, 0));
    }



    //요청 컨슈머 리스너 팩토리(재고 워커)
    @Bean
    public ConcurrentKafkaListenerContainerFactory<Long, StockDecreaseRequestedEvent> kafkaListenerContainerFactory(
            ConsumerFactory<Long, StockDecreaseRequestedEvent> consumerFactory,
            DefaultErrorHandler errorHandler
    ) {
        ConcurrentKafkaListenerContainerFactory<Long, StockDecreaseRequestedEvent> kafkaListenerContainerFactory = new ConcurrentKafkaListenerContainerFactory<>();
        kafkaListenerContainerFactory.setConsumerFactory(consumerFactory);
        kafkaListenerContainerFactory.setCommonErrorHandler(errorHandler);
        kafkaListenerContainerFactory.setConcurrency(12);
        kafkaListenerContainerFactory.getContainerProperties().setObservationEnabled(true);
        kafkaListenerContainerFactory.getContainerProperties().setPollTimeout(200);
        // 저지연 옵션을 코드에서 잡고 싶으면 여기서 pollTimeout 등 추가
        return kafkaListenerContainerFactory;
    }
}
