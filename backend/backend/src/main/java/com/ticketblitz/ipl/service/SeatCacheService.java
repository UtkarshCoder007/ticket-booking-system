package com.ticketblitz.ipl.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketblitz.ipl.domain.Seat;
import com.ticketblitz.ipl.repository.SeatRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeatCacheService {

    private static final Logger log = LoggerFactory.getLogger(SeatCacheService.class);

    private final SeatRepository seatRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final boolean warmOnStartup;
    private final ObjectMapper objectMapper;

    public SeatCacheService(
            SeatRepository seatRepository,
            RedisTemplate<String, String> redisTemplate,
            ObjectMapper objectMapper,
            @Value("${seat.cache.warm-on-startup:false}") boolean warmOnStartup) {

        this.seatRepository = seatRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.warmOnStartup = warmOnStartup;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmCachesOnStartup() {
        if (!warmOnStartup) return;

        try {
            log.info("Warming seat caches in Redis (startup)");
            rebuildAllCaches();
            log.info("Seat cache warmup complete");
        } catch (Exception e) {
            log.warn("Seat cache warmup skipped/failed: {}", e.getMessage());
        }
    }

    /* ------------------------------------------------ */
    /* Cache seats for one match */
    /* ------------------------------------------------ */
    public void cacheSeatsForMatch(Long matchId) {

        List<Seat> seats = seatRepository.findByMatch_Id(matchId);

        Map<String, Map<String, List<Seat>>> grouped =
                seats.stream()
                        .collect(Collectors.groupingBy(
                                Seat::getCategory,
                                Collectors.groupingBy(Seat::getRowLabel)
                        ));

        for (Map.Entry<String, Map<String, List<Seat>>> categoryEntry : grouped.entrySet()) {

            String category = categoryEntry.getKey();

            String rowsKey = "match:" + matchId +
                    ":category:" + category +
                    ":rows";

            redisTemplate.delete(rowsKey);

            for (Map.Entry<String, List<Seat>> rowEntry :
                    categoryEntry.getValue().entrySet()) {

                String row = rowEntry.getKey();

                redisTemplate.opsForSet().add(rowsKey, row);

                String rowKey = buildRowKey(matchId, category, row);
                redisTemplate.delete(rowKey);

                for (Seat seat : rowEntry.getValue()) {

                    redisTemplate.opsForSet()
                            .add(rowKey, String.valueOf(seat.getSeatNumber()));

                    String lookupKey =
                            buildSeatLookupKey(matchId, row, seat.getSeatNumber());

                    redisTemplate.opsForValue()
                            .set(lookupKey, String.valueOf(seat.getId()));

                    String metaKey = buildSeatMetaKey(seat.getId());

                    String metaValue =
                            category + ":" + row + ":" + seat.getSeatNumber();

                    redisTemplate.opsForValue().set(metaKey, metaValue);
                }
            }
        }

        cacheSeatLayout(matchId, seats);
    }

    /* ------------------------------------------------ */
    /* Layout cache */
    /* ------------------------------------------------ */
    private void cacheSeatLayout(Long matchId, List<Seat> seats) {
        try {
            String layoutKey = "match:" + matchId + ":seatlayout";

            List<Map<String, Object>> layout =
                    seats.stream().map(seat -> {
                        Map<String, Object> m = new HashMap<>();
                        m.put("seatId", seat.getId());
                        m.put("row", seat.getRowLabel());
                        m.put("seatNumber", seat.getSeatNumber());
                        m.put("category", seat.getCategory());
                        m.put("price", seat.getPrice());
                        m.put("status", seat.getStatus().name());
                        return m;
                    }).toList();

            redisTemplate.opsForValue()
                    .set(layoutKey, objectMapper.writeValueAsString(layout));

            log.info("Seat layout cached for match {}", matchId);

        } catch (Exception e) {
            log.error("Failed caching seat layout", e);
        }
    }

    /* ------------------------------------------------ */
    /* Rebuild all caches */
    /* ------------------------------------------------ */
    @Transactional
    public void rebuildAllCaches() {

        Set<String> keys = redisTemplate.keys("match:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }

        List<Seat> allSeats = seatRepository.findAll();

        Map<Long, List<Seat>> grouped =
                allSeats.stream()
                        .collect(Collectors.groupingBy(
                                s -> s.getMatch().getId()
                        ));

        for (Map.Entry<Long, List<Seat>> entry : grouped.entrySet()) {
            cacheSeatsForMatch(entry.getKey());
        }
    }

    @Transactional
    public void rebuildCacheForMatch(Long matchId) {

        Set<String> keys = redisTemplate.keys("match:" + matchId + ":*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }

        cacheSeatsForMatch(matchId);
    }


    public void removeSeatFromAvailability(Seat seat) {
        String rowKey =
                "match:" + seat.getMatch().getId()
                        + ":category:" + seat.getCategory()
                        + ":row:" + seat.getRowLabel();

        redisTemplate.opsForSet()
                .remove(rowKey, String.valueOf(seat.getSeatNumber()));
    }

    private String buildSeatMetaKey(Long seatId) {
        return "seat:meta:" + seatId;
    }

    private String buildRowKey(Long matchId, String category, String row) {
        return "match:" + matchId +
                ":category:" + category +
                ":row:" + row;
    }

    private String buildSeatLookupKey(Long matchId, String row, int seatNumber) {
        return "match:" + matchId +
                ":seatmap:" + row +
                ":" + seatNumber;
    }
}
