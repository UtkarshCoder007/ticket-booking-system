package com.ticketblitz.ipl.kafka.producer;

import com.ticketblitz.ipl.kafka.event.BookingRequestEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class BookingProducer {

    private static final String TOPIC = "booking-requests";
    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public BookingProducer(KafkaTemplate<String, byte[]> kafkaTemplate, ObjectMapper objectMapper){
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendBookingRequest(BookingRequestEvent event){
        try{
            byte[] payload = objectMapper.writeValueAsBytes(event);
            kafkaTemplate.send(TOPIC, payload);
        }
        catch (Exception e){
            throw new RuntimeException("Failed to serialize booking event.", e);
        }
    }
}
