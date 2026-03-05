import { useLocation, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { Loader2 } from 'lucide-react';
import { processPayment } from '../api/paymentService';
import { confirmBooking } from '../api/bookingService';

export default function CheckoutPage() {
  const loc = useLocation();
  const navigate = useNavigate();
  const data = loc.state as
    | {
        matchId: number;
        category: string;
        quantity: number;
        bookingId?: string | null;
        seatIds?: number[];
        totalAmount: number;
      }
    | undefined;

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  if (!data) {
    navigate('/dashboard');
    return null;
  }

  const { matchId, category, quantity, seatIds, totalAmount } = data;

  const bookingIdFromRecommend = (data as any)?.bookingId ?? null;

  // ensure we always have a valid array
  const safeSeatIds = seatIds ?? [];

  const onPay = async () => {
    setLoading(true);
    setError(null);

    try {
      // seats are already held during recommendation
      const heldSeatIds = safeSeatIds;

      // 1. Request payment (backend will generate booking id)
      const payment = await processPayment({
        bookingId: bookingIdFromRecommend ?? undefined,
        matchId,
        seatIds: heldSeatIds,
        amount: totalAmount
      });

      if (!payment.paymentId) {
        setError(payment.message || 'Payment failed');
        return;
      }

      // 2. Confirm booking using backend booking id if provided
      const bookingIdFromPayment = payment.bookingId ?? undefined;

      const bookingRes = await confirmBooking({
        bookingId: bookingIdFromPayment,
        matchId,
        seatIds: heldSeatIds,
        paymentId: payment.paymentId,
      });

      const returnedBookingId = bookingRes?.bookingId || payment.bookingId || null;

      const bookingMessage = bookingRes?.message || 'BOOKING_PROCESSING';

      // 3. Navigate to confirmation
      navigate('/booking/confirmation', {
        state: {
          bookingId: returnedBookingId,
          paymentId: payment.paymentId,
          matchId,
          seatIds: heldSeatIds,
          bookingMsg: bookingMessage,
        },
      });

    } catch (err: any) {
      setError(err?.message || 'Checkout failed');
    } finally {
      setLoading(false);
    }
  };


  return (
    <div className="min-h-screen bg-gray-950 text-white p-6 md:p-10">
      <div className="max-w-3xl mx-auto">
        <h2 className="text-2xl font-bold mb-4">Checkout</h2>

        <div className="bg-gray-900/40 border border-gray-800 rounded-2xl p-6 mb-6">
          <div className="text-sm text-gray-400">Match</div>
          <div className="text-lg font-semibold">Match #{matchId}</div>

          <div className="mt-4 text-sm text-gray-400">Category</div>
          <div className="font-medium">{category}</div>

          <div className="mt-4 text-sm text-gray-400">Quantity</div>
          <div className="font-medium">{quantity}</div>

          <div className="mt-4 text-sm text-gray-400">Total</div>
          <div className="text-2xl font-bold">&#8377;{totalAmount.toFixed(2)}</div>
        </div>

        {error && <div className="mb-4 text-red-400">{error}</div>}

        <button
          onClick={onPay}
          disabled={loading}
          className="w-full bg-green-600 hover:bg-green-500 disabled:opacity-50 disabled:cursor-not-allowed text-white font-semibold py-3 rounded-xl transition flex items-center justify-center gap-2"
        >
          {loading && <Loader2 className="w-4 h-4 animate-spin" />}
          Pay & Confirm Booking
        </button>

        <button
          onClick={() => navigate(-1)}
          className="mt-4 w-full bg-gray-800 text-gray-300 py-2 rounded-lg"
        >
          Back
        </button>
      </div>
    </div>
  );
}