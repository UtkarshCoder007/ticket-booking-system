import api from "./axiosConfig";

const API_BASE = "/bookings";

/* ================================
   Types
================================ */

export interface ConfirmBookingRequest {
  bookingId?: string;
  matchId: number;
  seatIds: number[];
  paymentId: string;
}

export interface ReceiptRequest {
  bookingId?: string | null;
  paymentId: string;
  matchId: number;
  seatIds: number[];
}

/* ================================
   Confirm booking
================================ */

export const confirmBooking = async (
  payload: ConfirmBookingRequest
) => {
  const res = await api.post(`${API_BASE}/confirm`, payload);
  return res.data;
};

/* ================================
   Receipt fetch
================================ */

export const getReceipt = async (payload: ReceiptRequest) => {
  const res = await api.post(`${API_BASE}/receipt`, payload);
  return res.data;
};