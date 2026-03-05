package com.ticketblitz.ipl.service;

import com.ticketblitz.ipl.repository.SeatRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Service
public class SeatHoldService {

    private static final Duration HOLD_DURATION = Duration.ofMinutes(5);

    private final RedisTemplate<String, String> redisTemplate;
    private final SeatRepository seatRepository;

    private final DefaultRedisScript<Long> holdSeatsScript;

    public SeatHoldService(StringRedisTemplate redisTemplate,
                           SeatRepository seatRepository) {

        this.redisTemplate = redisTemplate;
        this.seatRepository = seatRepository;

        /*
         * Lua script:
         * 1. Check all seats are free
         * 2. Hold all seats atomically
         */
        this.holdSeatsScript = new DefaultRedisScript<>();
        holdSeatsScript.setScriptText(
                "for i=1,#KEYS do " +
                        "if redis.call('exists', KEYS[i]) == 1 then return 0 end " +
                        "end " +

                        "for i=1,#KEYS do " +
                        "redis.call('set', KEYS[i], ARGV[1], 'PX', ARGV[2]) " +
                        "end " +

                        "return 1"
        );

        holdSeatsScript.setResultType(Long.class);
    }

    /* ------------------------------------------------ */
    /* Atomic multi-seat hold */
    /* ------------------------------------------------ */
    public void holdSeatsAtomic(List<Long> seatIds,
                                Long matchId,
                                Long userId) {

        List<String> keys = seatIds.stream()
                .map(this::buildSeatKey)
                .toList();

        List<String> args = List.of(
                userId.toString(),
                String.valueOf(HOLD_DURATION.toMillis())
        );

        Long result = redisTemplate.execute(
                holdSeatsScript,
                keys,
                args.toArray()
        );

        if (result == null || result == 0L) {
            throw new IllegalStateException("One or more seats already held");
        }
    }

    /* ------------------------------------------------ */
    /* Holder lookup */
    /* ------------------------------------------------ */
    public Optional<Long> getSeatHolder(Long seatId) {

        String value = redisTemplate.opsForValue()
                .get(buildSeatKey(seatId));

        if (value == null) {
            return Optional.empty();
        }

        return Optional.of(Long.parseLong(value));
    }

    /* ------------------------------------------------ */
    /* Fetch held seats in bulk */
    /* ------------------------------------------------ */
    public Set<Long> getHeldSeats(List<Long> seatIds) {

        List<String> keys = seatIds.stream()
                .map(this::buildSeatKey)
                .toList();

        List<String> values =
                redisTemplate.opsForValue().multiGet(keys);

        Set<Long> heldSeats = new HashSet<>();

        if (values == null) return heldSeats;

        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) != null) {
                heldSeats.add(seatIds.get(i));
            }
        }

        return heldSeats;
    }

    /* ------------------------------------------------ */
    /* Validate seat ownership before booking */
    /* ------------------------------------------------ */
    public void validateSeatOwnership(List<Long> seatIds,
                                      Long userId) {

        for (Long seatId : seatIds) {

            Long holder = getSeatHolder(seatId)
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Seat " + seatId + " is not held")
                    );

            if (!holder.equals(userId)) {
                throw new IllegalStateException(
                        "Seat " + seatId +
                                " is held by another user");
            }
        }
    }

    /* ------------------------------------------------ */
    /* Release seat hold */
    /* ------------------------------------------------ */
    public void releaseSeat(Long seatId) {
        redisTemplate.delete(buildSeatKey(seatId));
    }

    /* ------------------------------------------------ */
    /* Key builder */
    /* ------------------------------------------------ */
    private String buildSeatKey(Long seatId) {
        return "seat:hold:" + seatId;
    }
}
