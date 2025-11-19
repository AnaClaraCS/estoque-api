package com.projeto.estoque.infrastructure.components;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.estoque.infrastructure.events.ProdutoLog;

import org.springframework.amqp.core.Queue;

@Component
public class RabbitMQProducer {
    @Autowired RabbitTemplate rabbitTemplate;
    @Autowired ObjectMapper objectMapper;
    @Autowired Queue queue;

    public void send(ProdutoLog produto) {
        try {
            var json = objectMapper.writeValueAsString(produto); 
            rabbitTemplate.convertAndSend(queue.getName(), json); 
        }
            catch(Exception e) {
            e.printStackTrace();
        }
    }
}