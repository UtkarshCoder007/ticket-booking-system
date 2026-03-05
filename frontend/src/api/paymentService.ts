import api from './axiosConfig';
import type { PaymentRequest, PaymentResponse } from '../types';

export async function processPayment(payload: PaymentRequest) {
  // IMPORTANT: send a plain JSON object; do not pre-stringify.
  const response = await api.post<PaymentResponse>('/payments/process', payload);
  return response.data;
}
