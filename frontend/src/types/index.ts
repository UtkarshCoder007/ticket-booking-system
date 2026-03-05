export interface Match{
    id: number;
    homeTeam: string;
    awayTeam: string;
    startTime: string;
    venue: string;
    bookingOpen: boolean;
}

export interface SeatAvailabilityResponse {
    id: number;
    row: string;
    number: number;
    category: string;
    price: number; // BigDecimal from backend
    status: string; // AVAILABLE | CONFIRMED | ...
}

export interface RecommendedSeatResponse {
    matchId: number;
    category: string;
    requestedSeats: number;
    bookingId?: string | null;
    seatIds: Array<{ seatId: number; row: string; seatNumber: number }>;
}

export interface SeatHoldResponse {
    bookingId: string;
    seatIds: number[];
    status: string;
    expiresInSeconds: number;
}

export interface PaymentRequest {
    bookingId?: string;
    matchId: number;
    seatIds: number[];
    userId?: number | null;
    amount: number;
}

export interface PaymentResponse {
    paymentId: string | null;
    bookingId?: string | null;
    matchId?: number | null;
    seatIds: number[] | null;
    message: string;
}
