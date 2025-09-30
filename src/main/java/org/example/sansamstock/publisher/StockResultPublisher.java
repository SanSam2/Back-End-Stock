package org.example.sansamstock.publisher;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.sansamstock.global.event.StockDecreaseRequestedEvent;
import org.example.sansamstock.global.event.StockDecreaseResultEvent;
import org.example.sansamstock.kafka.topic.KafkaTopics;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class StockResultPublisher {

    private final @Qualifier("resultKafkaTemplate")
    KafkaTemplate<String, StockDecreaseResultEvent> resultKafkaTemplate;

    // 단일 메서드: CONFIRMED
    public void publishConfirmed(StockDecreaseRequestedEvent req) {
        sendResult(StockDecreaseResultEvent.confirmed(req.aggregateId(), req.eventId()));
    }

    // 단일 메서드: REJECTED
    public void publishRejected(StockDecreaseRequestedEvent req, String reason) {
        sendResult(StockDecreaseResultEvent.rejected(req.aggregateId(), req.eventId(), reason));
    }


    private void sendResult(StockDecreaseResultEvent payload) {
        String topic = KafkaTopics.STOCK_DECREASE_RESULT;
        String key   = payload.orderId();
        resultKafkaTemplate.send(topic, key, payload)
                .whenComplete((r, ex) -> {
                    if (ex != null) {
                        log.error("Result publish FAIL topic={} key={} type={}",
                                topic, key, payload.type(), ex);
                    } else {
                        log.info("Result publish OK  topic={} p={} off={} key={} type={}",
                                r.getRecordMetadata().topic(),
                                r.getRecordMetadata().partition(),
                                r.getRecordMetadata().offset(),
                                key, payload.type());
                    }
                });
    }
}
