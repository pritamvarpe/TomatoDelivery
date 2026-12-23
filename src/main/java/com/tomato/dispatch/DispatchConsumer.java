package com.tomato.dispatch;

import com.rabbitmq.client.Channel;
import com.tomato.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class DispatchConsumer {

    private static final Logger log = LoggerFactory.getLogger(DispatchConsumer.class);

    private final GeoDispatchService geoDispatchService;

    public DispatchConsumer(GeoDispatchService geoDispatchService) {
        this.geoDispatchService = geoDispatchService;
    }

    @RabbitListener(queues = RabbitConfig.DISPATCH_QUEUE)
    public void onDispatch(Map<String, String> message,
                           Channel channel,
                           @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws Exception {
        try {
            UUID orderId = UUID.fromString(message.get("orderId"));
            log.info("Dispatching order {}", orderId);
            geoDispatchService.dispatch(orderId);
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("Dispatch failed: {}", e.getMessage());
            channel.basicNack(tag, false, false); // send to DLQ
        }
    }
}
