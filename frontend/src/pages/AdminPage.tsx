import { useEffect, useMemo, useState } from 'react';
import { adminCreateMatch, adminDeleteMatch, adminDeleteSeats, adminGenerateSeats, adminGetMatches } from '../api/adminService';
import type { Match } from '../types';
import { CalendarPlus, Trash2, LayoutGrid, RefreshCw } from 'lucide-react';

function toIsoLocal(dateTimeLocal: string) {
  // input like "2026-02-04T18:30"
  // backend expects LocalDateTime, Jackson typically accepts ISO without timezone
  return dateTimeLocal;
}

export default function AdminPage() {
  const [matches, setMatches] = useState<Match[]>([]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState<string | null>(null);
  const [err, setErr] = useState<string | null>(null);

  const [homeTeam, setHomeTeam] = useState('MI');
  const [awayTeam, setAwayTeam] = useState('CSK');
  const [venue, setVenue] = useState('Wankhede Stadium');
  const [startTime, setStartTime] = useState('');

  const [seatMatchId, setSeatMatchId] = useState<number | ''>('');
  const [totalRows, setTotalRows] = useState(10);
  const [seatsPerRow, setSeatsPerRow] = useState(12);
  const [pricingRules, setPricingRules] = useState([
    { fromRow: 1, toRow: 4, category: 'PREMIUM', price: 2500 },
    { fromRow: 5, toRow: 8, category: 'STANDARD', price: 1500 },
    { fromRow: 9, toRow: 10, category: 'ECONOMY', price: 800 },
  ]);

  const refresh = async () => {
    setLoading(true);
    setErr(null);
    setMsg(null);
    try {
      const data = await adminGetMatches();
      setMatches(data);
    } catch {
      setErr('Failed to load admin matches (are you logged in as ADMIN?).');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void refresh();
  }, []);

  const matchOptions = useMemo(() => matches.map((m) => ({ id: m.id, label: `${m.homeTeam} vs ${m.awayTeam} (#${m.id})` })), [matches]);

  const create = async () => {
    setErr(null);
    setMsg(null);
    try {
      const created = await adminCreateMatch({
        homeTeam,
        awayTeam,
        venue,
        startTime: toIsoLocal(startTime),
      });
      setMsg(`Match created: #${created.id}`);
      await refresh();
    } catch {
      setErr('Failed to create match.');
    }
  };

  const genSeats = async () => {
    setErr(null);
    setMsg(null);
    if (seatMatchId === '') {
      setErr('Pick a match to generate seats for.');
      return;
    }
    try {
      const res = await adminGenerateSeats(Number(seatMatchId), {
        totalRows,
        seatsPerRow,
        pricingRules,
      });
      setMsg(typeof res === 'string' ? res : 'Seats generated successfully.');
    } catch {
      setErr('Failed to generate seats (maybe seats already exist for this match).');
    }
  };

  const delSeats = async (matchId: number) => {
    setErr(null);
    setMsg(null);
    try {
      await adminDeleteSeats(matchId);
      setMsg(`Deleted seats for match #${matchId}`);
    } catch {
      setErr('Failed to delete seats.');
    }
  };

  const delMatch = async (matchId: number) => {
    setErr(null);
    setMsg(null);
    try {
      await adminDeleteMatch(matchId);
      setMsg(`Deleted match #${matchId}`);
      await refresh();
    } catch {
      setErr('Failed to delete match.');
    }
  };

  return (
    <div className="min-h-screen bg-gray-950 text-white p-6 md:p-10">
      <div className="max-w-7xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-blue-500">Admin</h1>
            <p className="text-gray-400 mt-1">Create matches and generate seat layouts</p>
          </div>
          <button
            onClick={() => void refresh()}
            className="flex items-center gap-2 px-4 py-2 bg-gray-900 border border-gray-800 rounded-xl text-gray-300 hover:bg-gray-800 transition"
          >
            <RefreshCw className="w-4 h-4" />
            Refresh
          </button>
        </div>

        {(err || msg) && (
          <div className={`mb-6 border rounded-xl p-4 ${err ? 'bg-red-500/10 border-red-500/30 text-red-300' : 'bg-green-500/10 border-green-500/30 text-green-200'}`}>
            {err || msg}
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-gray-900/40 border border-gray-800 rounded-2xl p-6">
            <div className="flex items-center gap-2 mb-4">
              <CalendarPlus className="w-5 h-5 text-blue-400" />
              <h2 className="text-xl font-bold">Create match</h2>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <input className="bg-gray-950 border border-gray-800 rounded-xl px-4 py-3" value={homeTeam} onChange={(e) => setHomeTeam(e.target.value)} placeholder="Home team" />
              <input className="bg-gray-950 border border-gray-800 rounded-xl px-4 py-3" value={awayTeam} onChange={(e) => setAwayTeam(e.target.value)} placeholder="Away team" />
              <input className="bg-gray-950 border border-gray-800 rounded-xl px-4 py-3 md:col-span-2" value={venue} onChange={(e) => setVenue(e.target.value)} placeholder="Venue" />
              <input
                type="datetime-local"
                className="bg-gray-950 border border-gray-800 rounded-xl px-4 py-3 md:col-span-2"
                value={startTime}
                onChange={(e) => setStartTime(e.target.value)}
              />
            </div>

            <button
              onClick={() => void create()}
              className="mt-4 w-full bg-blue-600 hover:bg-blue-500 text-white font-semibold py-3 rounded-xl transition"
            >
              Create match
            </button>
          </div>

          <div className="bg-gray-900/40 border border-gray-800 rounded-2xl p-6">
            <div className="flex items-center gap-2 mb-4">
              <LayoutGrid className="w-5 h-5 text-blue-400" />
              <h2 className="text-xl font-bold">Generate seats</h2>
            </div>

            <div className="space-y-3">
              <select
                className="w-full bg-gray-950 border border-gray-800 rounded-xl px-4 py-3"
                value={seatMatchId}
                onChange={(e) => setSeatMatchId(e.target.value ? Number(e.target.value) : '')}
              >
                <option value="">Select match</option>
                {matchOptions.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.label}
                  </option>
                ))}
              </select>

              <div className="grid grid-cols-2 gap-3">
                <input
                  type="number"
                  min={1}
                  className="bg-gray-950 border border-gray-800 rounded-xl px-4 py-3"
                  value={totalRows}
                  onChange={(e) => setTotalRows(Number(e.target.value))}
                />
                <input
                  type="number"
                  min={1}
                  className="bg-gray-950 border border-gray-800 rounded-xl px-4 py-3"
                  value={seatsPerRow}
                  onChange={(e) => setSeatsPerRow(Number(e.target.value))}
                />
              </div>

              <div className="bg-gray-950 border border-gray-800 rounded-xl p-4">
                <div className="text-sm font-semibold mb-3">Pricing rules</div>
                <div className="space-y-2">
                  {pricingRules.map((r, idx) => (
                    <div key={idx} className="grid grid-cols-4 gap-2">
                      <input
                        type="number"
                        min={1}
                        className="bg-gray-900 border border-gray-800 rounded-lg px-3 py-2 text-sm"
                        value={r.fromRow}
                        onChange={(e) => setPricingRules((p) => p.map((x, i) => (i === idx ? { ...x, fromRow: Number(e.target.value) } : x)))}
                      />
                      <input
                        type="number"
                        min={1}
                        className="bg-gray-900 border border-gray-800 rounded-lg px-3 py-2 text-sm"
                        value={r.toRow}
                        onChange={(e) => setPricingRules((p) => p.map((x, i) => (i === idx ? { ...x, toRow: Number(e.target.value) } : x)))}
                      />
                      <input
                        className="bg-gray-900 border border-gray-800 rounded-lg px-3 py-2 text-sm"
                        value={r.category}
                        onChange={(e) => setPricingRules((p) => p.map((x, i) => (i === idx ? { ...x, category: e.target.value } : x)))}
                      />
                      <input
                        type="number"
                        min={0}
                        className="bg-gray-900 border border-gray-800 rounded-lg px-3 py-2 text-sm"
                        value={r.price}
                        onChange={(e) => setPricingRules((p) => p.map((x, i) => (i === idx ? { ...x, price: Number(e.target.value) } : x)))}
                      />
                    </div>
                  ))}
                </div>
              </div>

              <button
                onClick={() => void genSeats()}
                className="w-full bg-green-600 hover:bg-green-500 text-white font-semibold py-3 rounded-xl transition"
              >
                Generate seats
              </button>
            </div>
          </div>
        </div>

        <div className="mt-8 bg-gray-900/40 border border-gray-800 rounded-2xl p-6">
          <h2 className="text-xl font-bold mb-4">Matches</h2>
          {loading ? (
            <div className="text-gray-400">Loading...</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="min-w-full text-sm">
                <thead className="text-gray-400">
                  <tr className="border-b border-gray-800">
                    <th className="text-left py-3 pr-4">ID</th>
                    <th className="text-left py-3 pr-4">Match</th>
                    <th className="text-left py-3 pr-4">Venue</th>
                    <th className="text-left py-3 pr-4">Start</th>
                    <th className="text-right py-3">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {matches.map((m) => (
                    <tr key={m.id} className="border-b border-gray-900">
                      <td className="py-3 pr-4 text-gray-200">#{m.id}</td>
                      <td className="py-3 pr-4 text-gray-200">
                        {m.homeTeam} vs {m.awayTeam}
                      </td>
                      <td className="py-3 pr-4 text-gray-300">{m.venue}</td>
                      <td className="py-3 pr-4 text-gray-300">{new Date(m.startTime).toLocaleString()}</td>
                      <td className="py-3 text-right">
                        <div className="flex justify-end gap-2">
                          <button
                            onClick={() => void delSeats(m.id)}
                            className="px-3 py-2 bg-gray-950 border border-gray-800 rounded-lg text-gray-300 hover:border-red-500/40 hover:text-red-300 transition"
                            title="Delete seats"
                          >
                            <LayoutGrid className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => void delMatch(m.id)}
                            className="px-3 py-2 bg-gray-950 border border-gray-800 rounded-lg text-gray-300 hover:border-red-500/40 hover:text-red-300 transition"
                            title="Delete match"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
