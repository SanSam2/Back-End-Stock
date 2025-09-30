package org.example.sansamstock.listener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.sansamstock.global.event.StockDecreaseRequestedEvent;
import org.example.sansamstock.global.exception.CustomException;
import org.example.sansamstock.global.exception.ErrorCode;
import org.example.sansamstock.kafka.topic.KafkaTopics;
import org.example.sansamstock.publisher.StockResultPublisher;
import org.example.sansamstock.service.StockService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;



@Component
@Slf4j
@RequiredArgsConstructor
public class StockDecreaseRequestedListener {
    private final StockService stockService;
    private final StockResultPublisher stockResultPublisher;


    @KafkaListener(
            topics = KafkaTopics.STOCK_DECREASE_REQUEST,
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void stockDecreaseRequested(StockDecreaseRequestedEvent event) {
        try{
            event.lines().forEach(
                    line -> stockService.decreaseStock(line.detailId(),line.quantity())
            );
            stockResultPublisher.publishConfirmed(event);
            log.info("재고 감소 성공 eventId = {}", event.eventId());
        }catch(CustomException e){
          if(e.getErrorCode() == ErrorCode.NOT_ENOUGH_STOCK){
              stockResultPublisher.publishRejected(event, "NOT_ENOUGH_STOCK");
              log.error("재고 부족 eventId = {}", event.eventId());
              return; //정상종료 시켜야하니까..
          }
        } catch(Exception e){
            stockResultPublisher.publishRejected(event, "SERVER_ERROR");
            log.error("재고 감소 실패 eventId = {}", event.eventId(), e);
            throw e;
        }
    }

}
