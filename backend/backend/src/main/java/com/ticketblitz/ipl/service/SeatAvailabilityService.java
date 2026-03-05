package com.ticketblitz.ipl.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketblitz.ipl.domain.BookingStatus;
import com.ticketblitz.ipl.domain.Seat;
import com.ticketblitz.ipl.dto.SeatAvailabilityResponse;
import com.ticketblitz.ipl.repository.SeatRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeatAvailabilityService {

    private final SeatRepository seatRepository;
    private final SeatHoldService seatHoldService;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public SeatAvailabilityService(SeatRepository seatRepository,
                                   SeatHoldService seatHoldService,
                                   RedisTemplate<String, String> redisTemplate,
                                   ObjectMapper objectMapper
    ){
        this.seatHoldService = seatHoldService;
        this.seatRepository = seatRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public List<SeatAvailabilityResponse> getSeatsForMatch(Long matchId){

        String layoutKey = "match:" + matchId + ":seatlayout";

        try {
            String json = redisTemplate.opsForValue().get(layoutKey);

            if (json != null) {
                return objectMapper.readValue(
                        json,
                        new TypeReference<List<SeatAvailabilityResponse>>() {}
                );
            }

        } catch (Exception e) {
            // fallback to DB
        }

        // fallback DB path
        List<Seat> seats = seatRepository.findByMatch_Id(matchId);

        return seats.stream()
                .map(seat -> new SeatAvailabilityResponse(
                        seat.getId(),
                        seat.getRowLabel(),
                        seat.getSeatNumber(),
                        seat.getCategory(),
                        seat.getPrice(),
                        seat.getStatus().name()
                ))
                .toList();
    }

}
