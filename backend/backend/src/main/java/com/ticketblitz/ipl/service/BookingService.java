package com.ticketblitz.ipl.service;

import com.ticketblitz.ipl.domain.Booking;
import com.ticketblitz.ipl.domain.BookingStatus;
import com.ticketblitz.ipl.domain.Match;
import com.ticketblitz.ipl.domain.Seat;
import com.ticketblitz.ipl.dto.BookingReceiptResponse;
import com.ticketblitz.ipl.dto.MatchReceiptDTO;
import com.ticketblitz.ipl.dto.SeatReceiptDTO;
import com.ticketblitz.ipl.repository.BookingRepository;
import com.ticketblitz.ipl.repository.MatchRepository;
import com.ticketblitz.ipl.repository.SeatRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatCacheService seatCacheService;
    private final SeatRepository seatRepository;
    private final SeatHoldService seatHoldService;
    private final MatchRepository matchRepository;

    public BookingService(BookingRepository bookingRepository, SeatRepository seatRepository, SeatHoldService seatHoldService, SeatCacheService seatCacheService, MatchRepository matchRepository){
        this.bookingRepository = bookingRepository;
        this.seatHoldService = seatHoldService;
        this.seatRepository = seatRepository;
        this.seatCacheService = seatCacheService;
        this.matchRepository = matchRepository;
    }
    @Transactional
    public void confirmBooking(Long matchId, List<Long> seatIds, Long userId, String transactionId) {

        seatHoldService.validateSeatOwnership(seatIds, userId);

        List<Seat> seats = seatRepository.findAllById(seatIds);

        if(seats.size() != seatIds.size()){
            throw new IllegalStateException("One or more seats not found.");
        }

        for (Seat seat : seats){
            Long holder = seatHoldService
                    .getSeatHolder(seat.getId())
                    .orElseThrow(() -> new IllegalStateException("Seat " +seat.getId()+  " is not held"));

            if(!holder.equals(userId)){
                throw new IllegalStateException("Seat " +seat.getId() + " is held by another user");
            }

            if (seat.getStatus() == BookingStatus.CONFIRMED){
                throw new IllegalStateException("Seat " +seat.getId()+" is already booked." );
            }
        }

        for (Seat seat : seats){
            Booking booking = new Booking();
            booking.setMatchId(matchId);
            booking.setSeatId(seat.getId());
            booking.setUserId(userId);
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setTransactionId(transactionId);

            bookingRepository.save(booking);

            seat.setStatus(BookingStatus.CONFIRMED);
            seatRepository.save(seat);
            seatHoldService.releaseSeat(seat.getId());
            seatCacheService.removeSeatFromAvailability(seat);

        }

    }
    public BookingReceiptResponse buildReceipt(
            String bookingId,
            String paymentId,
            Long matchId,
            List<Long> seatIds
    ) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalStateException("Match not found"));

        List<Seat> seats = seatRepository.findAllById(seatIds);

        BigDecimal totalAmount = seats.stream()
                .map(Seat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<SeatReceiptDTO> seatDtos = seats.stream()
                .map(seat -> new SeatReceiptDTO(
                        seat.getRowLabel(),
                        seat.getSeatNumber(),
                        seat.getCategory(),
                        seat.getPrice()
                ))
                .toList();

        MatchReceiptDTO matchDto = new MatchReceiptDTO(
                match.getHomeTeam() + " vs " + match.getAwayTeam(),
                match.getVenue(),
                match.getStartTime()
        );

        return new BookingReceiptResponse(
                bookingId,
                paymentId,
                matchDto,
                seatDtos,
                totalAmount
        );
    }



}
