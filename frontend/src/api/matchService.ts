import api from "./axiosConfig";
import type { Match } from '../types';

export const getAllMatches = async () => {
    const response = await api.get<Match[]>('/matches');
    return response.data;
};

export const getAdminMatches = async () => {
    const response = await api.get<Match[]>('/admin/matches');
    return response.data;
};