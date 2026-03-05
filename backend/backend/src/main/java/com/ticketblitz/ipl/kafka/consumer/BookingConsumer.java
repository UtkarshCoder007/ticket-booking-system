    package com.ticketblitz.ipl.kafka.consumer;

    import com.ticketblitz.ipl.dto.BookingRequest;
    import com.ticketblitz.ipl.kafka.event.BookingRequestEvent;
    import com.ticketblitz.ipl.service.BookingService;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import org.springframework.kafka.annotation.KafkaListener;
    import org.springframework.stereotype.Service;
    import com.fasterxml.jackson.databind.ObjectMapper;

    import java.io.IOException;

    @Service
    public class BookingConsumer {

        private static final Logger log = LoggerFactory.getLogger(BookingConsumer.class);

        private final BookingService bookingService;
        private final ObjectMapper objectMapper;

        public BookingConsumer(BookingService bookingService, ObjectMapper objectMapper){
            this.bookingService = bookingService;
            this.objectMapper = objectMapper;

        }

        @KafkaListener(
                topics = "booking-requests",
                groupId = "${spring.kafka.consumer.group-id:booking-consumers}"
        )
        public void processBooking(byte[] message){
            BookingRequestEvent event = null;
            try{
                event = objectMapper.readValue(message, BookingRequestEvent.class);
                log.info("Processing booking for Match ID: {}, User ID: {}", event.matchId(), event.userId());

                bookingService.confirmBooking(
                        event.matchId(),
                        event.seatIds(),
                        event.userId(),
                        event.bookingId()
                );
                log.info("Booking Confirmed for User ID: {}", event.userId());
            }
            catch (IOException e){
                log.error("Failed to deserialize message: {}", new String(message), e);
            }
            catch (IllegalStateException e){
                log.warn("Booking rejected for User ID: {}. Reason: {}", (event != null ? event.userId() : "Unknown"), e.getMessage());

            }
            catch (Exception e){
                log.error("Unexpected system error processing booking", e);
            }
        }
    }
