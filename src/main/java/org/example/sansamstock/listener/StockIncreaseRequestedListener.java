package org.example.sansamstock.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.sansamstock.global.event.StockIncreaseRequestedEvent;
import org.example.sansamstock.kafka.topic.KafkaTopics;

import org.example.sansamstock.service.StockService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;



@Component
@Slf4j
@RequiredArgsConstructor
public class StockIncreaseRequestedListener {

    private final StockService stockService;

    @KafkaListener(
            topics = KafkaTopics.STOCK_INCREASE_REQUEST,
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void stockDecreaseRequested(StockIncreaseRequestedEvent event) {
        try{
            stockService.increaseStock(event.detailId(),event.quantity());
            log.info("재고 증가 성공 eventId = {}", event.eventId());
        }catch(Exception e){
            log.error("재고 증가 실패 eventId = {}", event.eventId(), e);
            throw e;
        }
    }


}
