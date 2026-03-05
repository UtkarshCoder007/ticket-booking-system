import api from './axiosConfig';
import type { RecommendedSeatResponse, SeatAvailabilityResponse } from '../types';

export async function getMatchSeats(matchId: number) {
  const response = await api.get(`/matches/${matchId}/seats`);
  const data = response.data;

  // Normalize different possible backend shapes:
  // - array of seats
  // - object with a `seats` array
  if (Array.isArray(data)) return data as SeatAvailabilityResponse[];
  if (data && Array.isArray((data as any).seats)) return (data as any).seats as SeatAvailabilityResponse[];

  // If unexpected shape, return empty array so the UI doesn't crash.
  return [] as SeatAvailabilityResponse[];
}

export async function recommendSeats(matchId: number, category: string, count: number) {
  const response = await api.post<RecommendedSeatResponse>(`/seats/recommend`, {
    matchId,
    category,
    seatCount: count,
  });
  return response.data;
}

export async function holdSeats(matchId: number, seatIds: number[]) {
  const response = await api.post('/seats/hold', { matchId, seatIds });
  return response.data as { bookingId: string; seatIds: number[]; status: string; expiresInSeconds: number };
}

