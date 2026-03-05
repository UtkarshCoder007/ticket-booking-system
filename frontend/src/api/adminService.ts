import api from './axiosConfig';
import type { Match } from '../types';

export async function adminGetMatches() {
  const response = await api.get<Match[]>('/admin/matches');
  return response.data;
}

export async function adminCreateMatch(params: {
  homeTeam: string;
  awayTeam: string;
  venue: string;
  startTime: string; // ISO
}) {
  const response = await api.post<Match>('/admin/matches', params);
  return response.data;
}

export async function adminGenerateSeats(
  matchId: number,
  params: {
    totalRows: number;
    seatsPerRow: number;
    pricingRules: Array<{ fromRow: string; toRow: string; category: string; price: string }>;
  }
) {
  const response = await api.post(`/admin/matches/${matchId}/seats`, params);
  return response.data as string;
}

export async function adminDeleteMatch(matchId: number) {
  await api.delete(`/admin/matches/${matchId}`);
}

export async function adminDeleteSeats(matchId: number) {
  await api.delete(`/admin/matches/${matchId}/seats`);
}
