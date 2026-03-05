import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ArrowLeft, Loader2 } from 'lucide-react';
import type { SeatAvailabilityResponse, RecommendedSeatResponse } from '../types';
import { getMatchSeats, recommendSeats } from '../api/seatService';

export default function MatchPage() {
  const params = useParams();
  const navigate = useNavigate();
  const matchId = Number(params.id);

  const [seats, setSeats] = useState<SeatAvailabilityResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [selectedCategory, setSelectedCategory] = useState<string>('');
  const [quantity, setQuantity] = useState<number>(1);
  const [quantityInput, setQuantityInput] = useState<string>('1');
  const [recommended, setRecommended] = useState<RecommendedSeatResponse | null>(null);
  const [useRecommendation, setUseRecommendation] = useState(false);

  const [checkoutLoading, setCheckoutLoading] = useState(false);
  const [lastUpdated, setLastUpdated] = useState<Date | null>(null);

  useEffect(() => {
    if (!Number.isFinite(matchId)) {
      navigate('/dashboard');
      return;
    }

    let cancelled = false;
    let isFirst = true;

    const fetch = async () => {
      if (isFirst) {
        setLoading(true);
        setError('');
      }
      try {
        const data = await getMatchSeats(matchId);
        if (!cancelled) {
          setSeats(data);
          setLastUpdated(new Date());
        }
      } catch {
        if (isFirst) {
          setError('Failed to load seats. Are seats generated for this match?');
        }
      } finally {
        if (isFirst) {
          setLoading(false);
          isFirst = false;
        }
      }
    };

    void fetch();
    const id = setInterval(fetch, 3000);
    return () => {
      cancelled = true;
      clearInterval(id);
    };
  }, [matchId, navigate]);

  const totalAmount = useMemo(() => {
    if (!selectedCategory) return 0;
    const catSeat = seats.find((s) => s.category === selectedCategory);
    const price = catSeat ? catSeat.price : 0;
    return price * quantity;
  }, [selectedCategory, seats, quantity]);

  const parseQuantityFromString = (val: string) => {
    const raw = String(val).replace(/^0+/, '');
    const n = Number(raw === '' ? '0' : raw);
    if (!Number.isFinite(n) || n < 1) return 1;
    return Math.floor(n);
  };

  // checkout is handled on the dedicated Checkout page

  const fetchRecommendation = async () => {
    if (!selectedCategory || quantity < 1) return;
    try {
      const res = await recommendSeats(matchId, selectedCategory, quantity);
      setRecommended(res);
      setUseRecommendation(false);
    } catch {
      setError('Failed to fetch recommendation.');
    }
  };

  const canCheckout = !!recommended && useRecommendation;

  return (
    <div className="min-h-screen bg-gray-950 text-white p-6 md:p-10">
      <div className="max-w-7xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <button
            onClick={() => navigate('/dashboard')}
            className="flex items-center gap-2 px-4 py-2 bg-gray-900 border border-gray-800 rounded-xl text-gray-300 hover:bg-gray-800 transition"
          >
            <ArrowLeft className="w-4 h-4" />
            Back
          </button>

          <div className="text-right">
            <div className="text-sm text-gray-400">Selected</div>
            <div className="text-lg font-semibold">
              {quantity} seat{quantity === 1 ? '' : 's'} &middot; &#8377;{totalAmount.toFixed(2)}
            </div>
          </div>
        </div>

        {error && (
          <div className={`mb-6 border rounded-xl p-4 bg-red-500/10 border-red-500/30 text-red-300`}>
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 bg-gray-900/40 border border-gray-800 rounded-2xl p-6">
            <div className="mb-4">
              <h2 className="text-xl font-bold">Choose Category & Quantity</h2>
              <div className="text-xs text-gray-400">Pick a category and the number of seats to purchase.</div>
            </div>

            {loading ? (
              <div className="flex justify-center py-16 text-gray-400">
                <Loader2 className="w-6 h-6 animate-spin" />
              </div>
            ) : (
              <div className="space-y-6">

                <div className="bg-gray-950 border border-gray-800 rounded-xl p-4">
                  <label className="block text-sm text-gray-300 mb-2">Category</label>
                  <select
                    value={selectedCategory}
                    onChange={(e) => setSelectedCategory(e.target.value)}
                    className="w-full bg-gray-900 border border-gray-700 rounded-lg px-3 py-2 text-sm"
                  >
                    <option value="">-- Select category --</option>
                    {Array.from(new Map(seats.map((s) => [s.category, s]))).map(([, s]) => (
                      <option key={s.category} value={s.category}>
                        {s.category} &middot; &#8377;{s.price}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="bg-gray-950 border border-gray-800 rounded-xl p-4 flex items-center gap-4">
                  <div>
                    <div className="text-sm text-gray-300">Quantity</div>
                    <input
                      type="number"
                      min={1}
                      value={quantityInput}
                      onChange={(e) => setQuantityInput(e.target.value)}
                      onBlur={() => {
                        const q = parseQuantityFromString(quantityInput);
                        setQuantity(q);
                        setQuantityInput(String(q));
                      }}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') {
                          const q = parseQuantityFromString(quantityInput);
                          setQuantity(q);
                          setQuantityInput(String(q));
                        }
                      }}
                      className="w-24 bg-gray-900 border border-gray-700 rounded-lg px-3 py-2 text-sm"
                    />
                    <div className="text-xs text-gray-400 mt-1">
                      Available: {selectedCategory ? seats.filter((s) => s.category === selectedCategory && s.status === 'AVAILABLE').length : '-'}
                    </div>
                  </div>

                  <div className="ml-auto text-right">
                    <div className="text-sm text-gray-400">Total</div>
                    <div className="text-lg font-semibold">&#8377;{totalAmount.toFixed(2)}</div>
                  </div>
                </div>

                <div className="flex gap-3">
                  <button
                    onClick={() => void fetchRecommendation()}
                    disabled={!selectedCategory || quantity < 1}
                    className="flex-1 bg-indigo-600 hover:bg-indigo-500 text-white font-semibold py-2 rounded-lg"
                  >
                    Recommend Seats
                  </button>

                  {useRecommendation && recommended ? (
                    <button
                      onClick={() => navigate('/checkout', { state: {
                          matchId,
                          category: recommended.category,
                          quantity: recommended.requestedSeats,
                          bookingId: recommended.bookingId ?? null,
                          seatIds: recommended.seatIds.map(s => s.seatId),
                          totalAmount
                        }})}
                      className="flex-1 bg-amber-600 hover:bg-amber-500 text-white font-semibold py-2 rounded-lg flex items-center justify-center gap-2"
                    >
                      Go to Checkout
                    </button>
                  ) : (
                    <div className="flex-1 flex items-center justify-center text-sm text-gray-400 italic">
                      Get a recommendation and click "Use Recommendation" to enable checkout
                    </div>
                  )}
                </div>

                {recommended && (
                  <div className="mt-4 bg-gray-900/20 border border-gray-800 rounded-lg p-3">
                    <div className="flex items-center justify-between">
                      <div>
                        <div className="text-sm text-gray-400">Recommended seats</div>
                        <div className="font-medium">{recommended.category} &middot; {recommended.requestedSeats} seats</div>
                      </div>

                      <div className="flex items-center gap-2">
                        <button
                          onClick={() => {
                            setUseRecommendation(true);
                            setQuantity(recommended.requestedSeats);
                            setQuantityInput(String(recommended.requestedSeats));
                          }}
                          className="bg-green-600 hover:bg-green-500 text-white px-3 py-1 rounded-lg"
                        >
                          Use Recommendation
                        </button>

                        <button
                          onClick={() => {
                            setRecommended(null);
                            setUseRecommendation(false);
                          }}
                          className="bg-gray-800 text-gray-300 px-3 py-1 rounded-lg"
                        >
                          Clear
                        </button>
                      </div>
                    </div>

                    <div className="mt-3 text-sm text-gray-300">
                      {recommended.seatIds.map((s) => (
                        <div key={s.seatId} className="inline-block mr-3">
                          Row {s.row} &#8226; Seat {s.seatNumber}
                        </div>
                      ))}
                    </div>
                  </div>
                )}

              </div>
            )}
          </div>

          <div className="bg-gray-900/40 border border-gray-800 rounded-2xl p-6">
            <h3 className="text-lg font-bold mb-4">Checkout</h3>
            <div className="space-y-4">
              <div className="text-xs text-gray-400 mb-1">Proceed to pay and confirm your booking.</div>

              <button
                onClick={() => navigate('/checkout', { state: {
                  matchId,
                  category: selectedCategory,
                  quantity,
                  bookingId: recommended?.bookingId ?? null,
                  seatIds: recommended ? recommended.seatIds.map(s => s.seatId) : [],
                  totalAmount
                }})}
                disabled={!canCheckout}
                className="w-full bg-amber-600 hover:bg-amber-500 disabled:opacity-50 disabled:cursor-not-allowed text-white font-semibold py-3 rounded-xl transition flex items-center justify-center gap-2"
              >
                {canCheckout ? `Go to Checkout \u20B9${totalAmount.toFixed(2)}` : 'Use recommendation to enable checkout'}
              </button>
            </div>
          </div>
        </div>
      </div>

      <div className="mt-8 bg-gray-900/40 border border-gray-800 rounded-2xl p-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-xl font-bold">Live seat availability</h2>
          {lastUpdated && <div className="text-xs text-gray-400">Last updated: {lastUpdated.toLocaleTimeString()}</div>}
        </div>

        <div className="overflow-x-auto">
          <table className="min-w-full text-sm table-auto">
            <thead className="text-gray-400">
              <tr className="border-b border-gray-800">
                <th className="text-left py-2 pr-4">Category</th>
                <th className="text-left py-2 pr-4">Price</th>
                <th className="text-right py-2 pr-4">Available</th>
                <th className="text-right py-2">Total</th>
              </tr>
            </thead>

            <tbody>
              {Array.from(new Map(seats.map(s => [s.category, s]))).map(([, sample]) => {
                const cat = sample.category;
                const price = sample.price;
                const total = seats.filter((s) => s.category === cat).length;
                const available = seats.filter((s) => s.category === cat && s.status === 'AVAILABLE').length;

                return (
                  <tr key={cat} className="border-b border-gray-900">
                    <td className="py-3 pr-4 text-gray-200">{cat}</td>
                    <td className="py-3 pr-4 text-gray-300">&#8377;{price}</td>
                    <td className="py-3 pr-4 text-right text-green-400 font-semibold">{available}</td>
                    <td className="py-3 text-right text-gray-300">{total}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>

    </div>
  );
}