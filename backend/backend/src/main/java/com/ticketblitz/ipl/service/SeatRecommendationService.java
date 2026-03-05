package com.ticketblitz.ipl.service;

import com.ticketblitz.ipl.dto.SeatInfo;
import com.ticketblitz.ipl.dto.SeatRecommendationResponse;
import com.ticketblitz.ipl.repository.SeatRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SeatRecommendationService {

    private final StringRedisTemplate redisTemplate;
    private final SeatHoldService seatHoldService;
    private final SeatRepository seatRepository;

    public SeatRecommendationService(
            StringRedisTemplate redisTemplate,
            SeatHoldService seatHoldService,
            SeatRepository seatRepository) {

        this.redisTemplate = redisTemplate;
        this.seatHoldService = seatHoldService;
        this.seatRepository = seatRepository;
    }

    /* ------------------------------------------------ */
    /* Recommendation only */
    /* ------------------------------------------------ */
    public SeatRecommendationResponse recommendSeats(
            Long matchId,
            String category,
            int seatCount) {

        List<Long> seatIds =
                findSeats(matchId, category, seatCount);

        if (seatIds.size() < seatCount) {
            return new SeatRecommendationResponse(
                    null,
                    matchId,
                    category,
                    seatCount,
                    Collections.emptyList(),
                    null,
                    0
            );

        }

        return new SeatRecommendationResponse(
                null,
                matchId,
                category,
                seatCount,
                mapSeatInfo(seatIds),
                null,
                0
        );

    }

    /* ------------------------------------------------ */
    /* Allocation (recommend + hold) */
    /* ------------------------------------------------ */
    public SeatRecommendationResponse allocateSeats(
            Long matchId,
            String category,
            int seatCount,
            Long userId) {

        int maxRetries = 5;

        for (int attempt = 0; attempt < maxRetries; attempt++) {

            List<Long> seatIds =
                    findSeats(matchId, category, seatCount);

            if (seatIds.size() < seatCount)
                break;

            try {
                System.out.println("Calling hold for: " + seatIds);

                seatHoldService.holdSeatsAtomic(
                        seatIds, matchId, userId);

                return new SeatRecommendationResponse(
                        null,
                        matchId,
                        category,
                        seatCount,
                        mapSeatInfo(seatIds),
                        null,
                        0
                );


            } catch (IllegalStateException e) {
                // retry if conflict
            }
        }

        return new SeatRecommendationResponse(
                null,
                matchId,
                category,
                seatCount,
                Collections.emptyList(),
                null,
                0
        );

    }

    /* ------------------------------------------------ */
    /* Find seats across rows */
    /* ------------------------------------------------ */
    private List<Long> findSeats(
            Long matchId,
            String category,
            int seatCount) {

        String rowsKey =
                "match:" + matchId +
                        ":category:" + category +
                        ":rows";

        Set<String> rows =
                redisTemplate.opsForSet().members(rowsKey);

        if (rows == null || rows.isEmpty())
            return Collections.emptyList();

        List<String> shuffledRows = new ArrayList<>(rows);
        Collections.shuffle(shuffledRows);

        for (String row : shuffledRows) {

            List<Long> seats =
                    findSeatsInRow(matchId, category, row, seatCount);

            if (seats.size() == seatCount)
                return seats;
        }

        return Collections.emptyList();
    }

    /* ------------------------------------------------ */
    /* New algorithm: random contiguous blocks */
    /* ------------------------------------------------ */
    private List<Long> findSeatsInRow(
            Long matchId,
            String category,
            String row,
            int seatCount) {

        String rowKey =
                "match:" + matchId +
                        ":category:" + category +
                        ":row:" + row;

        Set<String> members =
                redisTemplate.opsForSet().members(rowKey);

        if (members == null || members.isEmpty())
            return Collections.emptyList();

        List<Integer> seatNumbers = new ArrayList<>();

        for (String s : members) {
            try {
                seatNumbers.add(Integer.parseInt(s));
            } catch (Exception ignored) {}
        }

        seatNumbers.sort(Integer::compareTo);

        // Build lookup keys
        List<String> lookupKeys = seatNumbers.stream()
                .map(seat -> "match:" + matchId +
                        ":seatmap:" + row +
                        ":" + seat)
                .toList();

// Batch fetch seat IDs
        List<String> values =
                redisTemplate.opsForValue().multiGet(lookupKeys);

        Map<Integer, Long> seatMap = new HashMap<>();

        if (values != null) {
            for (int i = 0; i < values.size(); i++) {
                String val = values.get(i);
                if (val != null) {
                    seatMap.put(seatNumbers.get(i),
                            Long.parseLong(val));
                }
            }
        }


        // filter held seats
        Set<Long> heldSeats =
                seatHoldService.getHeldSeats(
                        new ArrayList<>(seatMap.values()));

        /* ---- FIND ALL CONTIGUOUS BLOCKS ---- */
        List<List<Long>> validBlocks = new ArrayList<>();

        for (int i = 0; i <= seatNumbers.size() - seatCount; i++) {

            List<Long> block = new ArrayList<>();
            boolean valid = true;

            for (int j = 0; j < seatCount; j++) {

                int currentSeat = seatNumbers.get(i + j);
                Long seatId = seatMap.get(currentSeat);

                if (seatId == null || heldSeats.contains(seatId)) {
                    valid = false;
                    break;
                }

                if (j > 0) {
                    int prevSeat = seatNumbers.get(i + j - 1);
                    if (currentSeat != prevSeat + 1) {
                        valid = false;
                        break;
                    }
                }

                block.add(seatId);
            }

            if (valid) {
                validBlocks.add(block);
            }
        }

        if (validBlocks.isEmpty())
            return Collections.emptyList();

        Collections.shuffle(validBlocks);
        return validBlocks.get(0);
    }

    /* ------------------------------------------------ */
    /* Helpers */
    /* ------------------------------------------------ */
    private Long getSeatId(
            Long matchId,
            String row,
            int seatNumber) {

        String key = "match:" + matchId +
                ":seatmap:" + row +
                ":" + seatNumber;

        String value = redisTemplate.opsForValue().get(key);

        return value == null ? null : Long.parseLong(value);
    }

    private List<SeatInfo> mapSeatInfo(List<Long> seatIds) {

        List<String> metaKeys = seatIds.stream()
                .map(id -> "seat:meta:" + id)
                .toList();

        List<String> metaValues =
                redisTemplate.opsForValue().multiGet(metaKeys);

        List<SeatInfo> result = new ArrayList<>();

        if (metaValues == null)
            return result;

        for (int i = 0; i < metaValues.size(); i++) {

            String meta = metaValues.get(i);
            if (meta == null) continue;

            // format: category:row:seatNumber
            String[] parts = meta.split(":");

            result.add(new SeatInfo(
                    seatIds.get(i),
                    parts[1],
                    Integer.parseInt(parts[2])
            ));
        }

        return result;
    }

}
