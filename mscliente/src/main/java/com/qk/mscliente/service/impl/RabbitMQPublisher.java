package com.qk.mscliente.service.impl;

import com.qk.mscliente.config.RabbitMQConfig;
import com.qk.mscliente.dto.ClientDto;
import com.qk.mscliente.util.StaticsMethods;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQPublisher {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendClientUpdate(ClientDto clientDto) {
        String json = StaticsMethods.toJsonString(clientDto);
        log.info("Sending client update to RabbitMQ: {}", json);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY, json);
    }
}
