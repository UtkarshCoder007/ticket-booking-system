import { useLocation, useNavigate } from 'react-router-dom';
import { useState, useEffect } from 'react';
import { getReceipt } from '../api/bookingService';
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';

type BookingConfirmationState = {
  bookingId: string | null;
  paymentId: string;
  seatIds: number[];
  matchId: number;
};

type ReceiptSeat = {
  row: string;
  seatNumber: number;
  category: string;
  price: number;
};

type Receipt = {
  bookingId: string;
  paymentId: string;
  match: {
    matchName: string;
    venue: string;
    startTime: string;
  };
  seats: ReceiptSeat[];
  totalAmount: number;
};

export default function BookingConfirmation() {
  const loc = useLocation();
  const navigate = useNavigate();
  const data = loc.state as BookingConfirmationState | null;

  const [receipt, setReceipt] = useState<Receipt | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);


  if (!data) {
    navigate('/dashboard');
    return null;
  }

  const { bookingId, paymentId, seatIds, matchId } = data;

  /* -----------------------
     Formatting helpers
  ----------------------- */
  const formatCurrency = (amount: number) =>
  `INR ${Number(amount || 0).toLocaleString('en-IN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })}`;


  const formatDateTime = (iso: string) => {
    const d = new Date(iso);
    return d.toLocaleString('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: 'numeric',
      minute: '2-digit',
      hour12: true,
    });
  };

  /* -----------------------
     Fetch receipt
  ----------------------- */
  const loadReceipt = async () => {
    setLoading(true);
    setError(null);

    try {
      const r = await getReceipt({
        bookingId,
        paymentId,
        matchId,
        seatIds,
      });

      setReceipt(r);
    } catch (err: any) {
      setError(err?.message || 'Failed to fetch receipt');
    } finally {
      setLoading(false);
    }
  };

  // Auto-load receipt when booking/payment info available
  useEffect(() => {
    if (bookingId && paymentId) {
      void loadReceipt();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [bookingId, paymentId]);

  /* -----------------------
     Derived seat info
  ----------------------- */
  const seatNumbers =
    receipt?.seats?.map((s) => s.seatNumber) || [];

  const rows =
    receipt?.seats?.map((s) => s.row) || [];

  const categories =
    receipt?.seats?.map((s) => s.category) || [];

  const uniqueRows = [...new Set(rows)];
  const uniqueCategories = [...new Set(categories)];

  /* -----------------------
     PDF generation
  ----------------------- */
  const generatePDF = () => {
    if (!receipt) return;

    const doc = new jsPDF();

    doc.setFontSize(20);
    doc.text('BOOKING RECEIPT', 105, 20, { align: 'center' });

    doc.setLineWidth(0.5);
    doc.line(20, 25, 190, 25);

    autoTable(doc, {
      startY: 35,
      head: [['Description', 'Details']],
      body: [
        ['Booking ID', receipt.bookingId],
        ['Payment ID', receipt.paymentId],
        ['Match', receipt.match.matchName],
        ['Venue', receipt.match.venue],
        ['Start Time', formatDateTime(receipt.match.startTime)],
        ['Category', uniqueCategories.join(', ')],
        ['Row(s)', uniqueRows.join(', ')],
        ['Seats', seatNumbers.join(', ')],
        ['Total Amount', formatCurrency(receipt.totalAmount)],
      ],
      theme: 'striped',
      headStyles: { fillColor: [37, 99, 235] },
    });

    doc.setFontSize(10);
    doc.setTextColor(150);
    doc.text(
      'Thank you for your purchase!',
      105,
      doc.internal.pageSize.height - 20,
      { align: 'center' }
    );

    doc.save(`Receipt_${bookingId}.pdf`);
  };

  /* -----------------------
     UI
  ----------------------- */
  return (
    <div className="min-h-screen bg-gray-950 text-white p-6">
      <div className="max-w-md mx-auto">
        <div className="text-center my-10">
          <div className="bg-green-500/10 text-green-500 w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4 border border-green-500/20">
            <svg
              className="w-8 h-8"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth="3"
                d="M5 13l4 4L19 7"
              ></path>
            </svg>
          </div>

          <h1 className="text-3xl font-bold">Booking Confirmed</h1>
          <p className="text-gray-400 mt-2">
            Your order was successful
          </p>
        </div>

        <div className="bg-white text-gray-900 rounded-3xl overflow-hidden shadow-2xl">
          <div className="bg-blue-600 p-4 text-white text-center">
            <p className="text-xs uppercase tracking-widest opacity-80">
              Transaction Summary
            </p>
          </div>

          <div className="p-6 space-y-4">
            <div className="flex justify-between border-b pb-2">
              <span className="text-gray-500 text-sm">
                Booking ID
              </span>
              <span className="font-bold text-sm">
                {bookingId}
              </span>
            </div>

            {receipt && (
              <>
                <div className="border-b pb-2">
                  <span className="text-gray-500 text-sm block">
                    Match
                  </span>
                  <span className="font-bold">
                    {receipt.match.matchName}
                  </span>
                </div>

                <div className="border-b pb-2">
                  <span className="text-gray-500 text-sm block">
                    Venue
                  </span>
                  <span className="font-bold">
                    {receipt.match.venue}
                  </span>
                </div>

                <div className="border-b pb-2">
                  <span className="text-gray-500 text-sm block">
                    Start Time
                  </span>
                  <span className="font-bold">
                    {formatDateTime(receipt.match.startTime)}
                  </span>
                </div>
              </>
            )}

            <div className="grid grid-cols-2 gap-4 border-b pb-2">
              <div>
                <span className="text-gray-500 text-sm block">
                  Row
                </span>
                <span className="font-bold">
                  {receipt ? uniqueRows.join(', ') : 'N/A'}
                </span>
              </div>

              <div>
                <span className="text-gray-500 text-sm block">
                  Category
                </span>
                <span className="font-bold">
                  {receipt ? uniqueCategories.join(', ') : 'N/A'}
                </span>
              </div>
            </div>

            <div className="border-b pb-2">
              <span className="text-gray-500 text-sm block">
                Seats
              </span>
              <span className="font-bold">
                {receipt
                  ? seatNumbers.join(', ')
                  : seatIds.join(', ')}
              </span>
            </div>

            <div className="pt-2 flex justify-between items-center">
              <span className="text-lg font-medium">
                Total Paid
              </span>
              <span className="text-2xl font-black text-blue-600">
                {receipt
                  ? formatCurrency(receipt.totalAmount)
                  : formatCurrency(0)}
              </span>
            </div>
          </div>

          <div className="p-6 pt-0">
            {receipt ? (
              <button
                onClick={generatePDF}
                className="w-full bg-gray-900 text-white py-3 rounded-xl font-bold hover:bg-black transition"
              >
                Download PDF Receipt
              </button>
            ) : (
              <button
                onClick={loadReceipt}
                disabled={loading}
                className="w-full bg-blue-600 text-white py-3 rounded-xl font-bold hover:bg-blue-700 transition"
              >
                {loading
                  ? 'Generating...'
                  : 'View Receipt Details'}
              </button>
            )}
          </div>
        </div>

        <button
          onClick={() => navigate('/dashboard')}
          className="w-full mt-6 text-gray-500 hover:text-white transition text-sm font-medium"
        >
          Back to Dashboard
        </button>

        {error && (
          <p className="text-red-500 text-center mt-4">
            {error}
          </p>
        )}
      </div>
    </div>
  );
}
