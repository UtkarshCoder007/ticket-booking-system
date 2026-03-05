package com.ticketblitz.ipl.service.admin;

import com.ticketblitz.ipl.domain.BookingStatus;
import com.ticketblitz.ipl.domain.Match;
import com.ticketblitz.ipl.domain.Seat;
import com.ticketblitz.ipl.dto.admin.RowPricingRule;
import com.ticketblitz.ipl.dto.admin.SeatLayoutRequest;
import com.ticketblitz.ipl.exception.BadRequestException;
import com.ticketblitz.ipl.exception.ConflictException;
import com.ticketblitz.ipl.exception.ResourceNotFoundException;
import com.ticketblitz.ipl.repository.MatchRepository;
import com.ticketblitz.ipl.repository.SeatRepository;
import com.ticketblitz.ipl.service.SeatCacheService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminSeatService {

    private final MatchRepository matchRepository;
    private final SeatRepository seatRepository;
    private final SeatCacheService seatCacheService;

    public AdminSeatService(
            MatchRepository matchRepository,
            SeatRepository seatRepository,
            SeatCacheService seatCacheService
    ) {
        this.matchRepository = matchRepository;
        this.seatRepository = seatRepository;
        this.seatCacheService = seatCacheService;
    }

    public void generateSeatsForMatch(Long matchId, SeatLayoutRequest request) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        if (seatRepository.existsByMatch_Id(matchId)) {
            throw new ConflictException("Seats already generated for this match");
        }

        if (request.totalRows() <= 0 || request.seatsPerRow() <= 0) {
            throw new BadRequestException("Invalid rows or seats per row");
        }

        long totalSeats =
                (long) request.totalRows() * request.seatsPerRow();

        if (totalSeats > 100_000) {
            throw new BadRequestException("Seat count exceeds limit (100k)");
        }

        List<Seat> seats = new ArrayList<>();

        for (int rowNumber = 1; rowNumber <= request.totalRows(); rowNumber++) {

            RowPricingRule rule = findRule(rowNumber, request);

            String rowLabel = "R" + rowNumber;

            for (int seatNumber = 1; seatNumber <= request.seatsPerRow(); seatNumber++) {

                Seat seat = new Seat();
                seat.setMatch(match);
                seat.setRowLabel(rowLabel);
                seat.setSeatNumber(seatNumber);
                seat.setCategory(rule.category());
                seat.setPrice(rule.price());
                seat.setStatus(BookingStatus.AVAILABLE);

                seats.add(seat);
            }
        }

        // Bulk DB insert
        seatRepository.saveAll(seats);

        // Warm Redis cache
        seatCacheService.cacheSeatsForMatch(matchId);
    }

    private RowPricingRule findRule(int row, SeatLayoutRequest request) {
        return request.pricingRules().stream()
                .filter(r -> row >= r.fromRow() && row <= r.toRow())
                .findFirst()
                .orElseThrow(() ->
                        new BadRequestException("No pricing rule for row R" + row)
                );
    }
}
