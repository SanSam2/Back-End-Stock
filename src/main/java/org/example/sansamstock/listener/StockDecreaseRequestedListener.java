package org.example.sansamstock.listener;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.sansamstock.global.event.StockDecreaseRequestedEvent;
import org.example.sansamstock.service.StockService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static org.example.sansamstock.rabbitmq.RabbitNames.Q_REQ;


@Component
@Slf4j
@RequiredArgsConstructor
public class StockDecreaseRequestedListener {
    private final StockService stockService;

    @RabbitListener(queues = Q_REQ, concurrency = "3")
    public void onMessage(StockDecreaseRequestedEvent event, Message message, Channel channel) throws IOException{
        long tag = message.getMessageProperties().getDeliveryTag();
        try{
            event.lines().forEach(
                    line -> stockService.decreaseStock(line.detailId(), line.quantity())
            );
            channel.basicAck(tag,false);
        }catch(Exception e){
            log.error("재고 감소 실패, DLX 보내짐, eventId={}", event.eventId());
            channel.basicNack(tag,false,false);
        }
    }

}
