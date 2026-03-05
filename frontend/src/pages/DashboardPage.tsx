import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getAdminMatches, getAllMatches } from '../api/matchService';
import type { Match } from '../types';
import { Calendar, MapPin, Trophy, ArrowRight, LogOut } from 'lucide-react';
import { getAuthRole } from '../utils/jwt';

export default function DashboardPage() {
    const [matches, setMatches] = useState<Match[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const navigate = useNavigate();
    const role = getAuthRole();

    // 1. Fetch matches when page loads
    useEffect(() => {
        const fetchMatches = async () => {
            try {
                if (role === 'ADMIN') {
                    const data = await getAdminMatches();
                    setMatches(data);
                } else {
                    const data = await getAllMatches();
                    setMatches(data);
                }
            } catch {
                setError('Failed to load matches. Is the backend running?');
            } finally {
                setLoading(false);
            }
        };

        fetchMatches();
    }, [role]);

    // 2. Logout function
    const handleLogout = () => {
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        navigate('/login');
    };

    return (
        <div className="min-h-screen bg-gray-950 p-6 md:p-12 text-white">
            {/* --- Header --- */}
            <header className="flex justify-between items-center mb-12 max-w-7xl mx-auto border-b border-gray-800 pb-6">
                <div>
                    <h1 className="text-3xl font-bold text-blue-500">TicketBlitz IPL</h1>
                    <p className="text-gray-400 mt-1">Select a match to book your seats</p>
                </div>
                <div className="flex items-center gap-3">
                    {role === 'ADMIN' && (
                        <button
                            onClick={() => navigate('/admin')}
                            className="px-4 py-2 bg-gray-900 border border-gray-700 rounded-lg text-gray-300 hover:bg-gray-800 transition"
                        >
                            Admin
                        </button>
                    )}
                    <button 
                        onClick={handleLogout}
                        className="flex items-center gap-2 px-4 py-2 bg-gray-900 border border-gray-700 rounded-lg text-gray-300 hover:bg-red-900/20 hover:text-red-400 hover:border-red-900 transition"
                    >
                        <LogOut className="w-4 h-4" />
                        Logout
                    </button>
                </div>
            </header>

            {/* --- Error Message --- */}
            {error && (
                <div className="max-w-7xl mx-auto mb-8 bg-red-500/10 border border-red-500/50 text-red-400 p-4 rounded-lg text-center">
                    {error}
                </div>
            )}

            {/* --- Loading Spinner --- */}
            {loading ? (
                <div className="flex justify-center mt-20">
                    <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-blue-500"></div>
                </div>
            ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 max-w-7xl mx-auto">
                    {matches.map((match) => (
                        <div 
                            key={match.id} 
                            className="bg-gray-900 border border-gray-800 rounded-2xl p-6 hover:border-blue-500/50 hover:shadow-xl hover:shadow-blue-500/10 transition-all group relative overflow-hidden"
                        >
                            {/* Card Header */}
                            <div className="flex items-center justify-between mb-6 relative z-10">
                                <div className="bg-blue-900/20 p-3 rounded-full">
                                    <Trophy className="w-6 h-6 text-blue-400" />
                                </div>
                                <span className={`text-xs font-semibold px-3 py-1 rounded-full border ${match.bookingOpen ? 'bg-green-500/10 text-green-400 border-green-500/20' : 'bg-red-500/10 text-red-400 border-red-500/20'}`}>
                                    {match.bookingOpen ? 'Booking Open' : 'Closed'}
                                </span>
                            </div>

                            {/* Teams */}
                            <h2 className="text-xl font-bold text-white mb-1 relative z-10">
                                {match.homeTeam}
                            </h2>
                            <p className="text-gray-500 text-sm mb-1 relative z-10">vs</p>
                            <h2 className="text-xl font-bold text-white mb-6 relative z-10">
                                {match.awayTeam}
                            </h2>

                            {/* Details */}
                            <div className="space-y-3 mb-8 border-t border-gray-800 pt-4 relative z-10">
                                <div className="flex items-center text-gray-400 text-sm">
                                    <Calendar className="w-4 h-4 mr-3 text-blue-500" />
                                    {new Date(match.startTime).toLocaleString()}
                                </div>
                                <div className="flex items-center text-gray-400 text-sm">
                                    <MapPin className="w-4 h-4 mr-3 text-blue-500" />
                                    {match.venue}
                                </div>
                            </div>

                            {/* Action Button */}
                            <button 
                                onClick={() => navigate(`/match/${match.id}`)}
                                disabled={!match.bookingOpen}
                                className="w-full relative z-10 bg-gray-800 hover:bg-blue-600 text-white font-medium py-3 rounded-xl transition-colors flex items-center justify-center group-hover:bg-blue-600 disabled:opacity-50 disabled:cursor-not-allowed"
                            >
                                {match.bookingOpen ? 'Book Tickets' : 'Sold Out'}
                                {match.bookingOpen && <ArrowRight className="w-4 h-4 ml-2" />}
                            </button>

                            {/* Decorative gradient blob */}
                            <div className="absolute -bottom-10 -right-10 w-32 h-32 bg-blue-600/10 rounded-full blur-2xl group-hover:bg-blue-600/20 transition-all"></div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}
