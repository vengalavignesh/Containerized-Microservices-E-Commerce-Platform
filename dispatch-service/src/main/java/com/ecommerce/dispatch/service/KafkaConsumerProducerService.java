package com.ecommerce.dispatch.service;

import com.ecommerce.dispatch.dto.DispatchEvent;
import com.ecommerce.dispatch.dto.OrderEvent;
import com.ecommerce.dispatch.entity.DispatchRecord;
import com.ecommerce.dispatch.repository.DispatchRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KafkaConsumerProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerProducerService.class);
    private static final String REPLY_TOPIC = "order-dispatch-topic";

    private final DispatchRecordRepository dispatchRecordRepository;
    private final KafkaTemplate<String, DispatchEvent> kafkaTemplate;

    public KafkaConsumerProducerService(DispatchRecordRepository dispatchRecordRepository,
                                         KafkaTemplate<String, DispatchEvent> kafkaTemplate) {
        this.dispatchRecordRepository = dispatchRecordRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "order-placed-topic", groupId = "dispatch-group")
    public void consumeOrderEvent(OrderEvent orderEvent) {
        log.info("Received OrderEvent from 'order-placed-topic': {}", orderEvent);

        // Step 1: Create and save DispatchRecord with status PROCESSING
        String trackingId = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        DispatchRecord record = new DispatchRecord(
                orderEvent.getOrderNumber(),
                "PROCESSING",
                trackingId
        );
        dispatchRecordRepository.save(record);
        log.info("DispatchRecord saved: {}", record);

        // Step 2: Map to DispatchEvent and publish reply with status DISPATCHED
        DispatchEvent dispatchEvent = new DispatchEvent(
                orderEvent.getOrderNumber(),
                orderEvent.getItemId(),
                orderEvent.getQuantity(),
                "DISPATCHED"
        );
        kafkaTemplate.send(REPLY_TOPIC, dispatchEvent);
        log.info("DispatchEvent published to '{}': {}", REPLY_TOPIC, dispatchEvent);
    }
}
