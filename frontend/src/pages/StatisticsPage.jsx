import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { statisticsService } from '../services/statisticsService';
import { FiArrowLeft, FiTrendingUp, FiClock, FiBook, FiActivity } from 'react-icons/fi';

const StatisticsPage = () => {
  const { planId } = useParams();
  const navigate = useNavigate();
  const [statistics, setStatistics] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (planId) {
      loadStatistics();
    }
  }, [planId]);

  const loadStatistics = async () => {
    try {
      setLoading(true);
      const data = await statisticsService.getStatistics(parseInt(planId));
      setStatistics(data);
      setError(null);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load statistics');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading statistics...</p>
        </div>
      </div>
    );
  }

  if (error || !statistics) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <p className="text-red-600 mb-4">{error || 'Statistics not found'}</p>
          <button
            onClick={() => navigate(`/dashboard/${planId}`)}
            className="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
          >
            Back to Dashboard
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-[calc(100vh-4rem)] bg-gradient-to-br from-indigo-50 via-purple-50 to-pink-50 py-6 px-4 sm:px-6 lg:px-8">
      <div className="max-w-6xl mx-auto">
        <div className="mb-8">
          <button
            onClick={() => navigate(`/dashboard/${planId}`)}
            className="flex items-center gap-2 text-indigo-600 hover:text-indigo-800 mb-4 transition-colors font-medium"
          >
            <FiArrowLeft className="h-5 w-5" />
            Back to Dashboard
          </button>
          <h1 className="text-4xl font-bold bg-gradient-to-r from-indigo-600 to-purple-600 bg-clip-text text-transparent mb-2">
            Study Statistics
          </h1>
          <p className="text-gray-600 text-lg">Track your study performance and progress</p>
        </div>

        {/* Summary Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-6">
          <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
            <div className="flex items-center gap-3 mb-2">
              <FiClock className="h-6 w-6 text-indigo-600" />
              <span className="text-sm text-gray-600">Total Hours</span>
            </div>
            <div className="text-3xl font-bold text-indigo-600">
              {statistics.totalHoursStudied?.toFixed(1) || 0}
            </div>
          </div>

          <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
            <div className="flex items-center gap-3 mb-2">
              <FiTrendingUp className="h-6 w-6 text-green-600" />
              <span className="text-sm text-gray-600">Avg Daily Hours</span>
            </div>
            <div className="text-3xl font-bold text-green-600">
              {statistics.averageDailyHours?.toFixed(1) || 0}
            </div>
          </div>

          <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
            <div className="flex items-center gap-3 mb-2">
              <FiBook className="h-6 w-6 text-purple-600" />
              <span className="text-sm text-gray-600">Chapters Completed</span>
            </div>
            <div className="text-3xl font-bold text-purple-600">
              {statistics.totalChaptersCompleted || 0}
            </div>
          </div>

          <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
            <div className="flex items-center gap-3 mb-2">
              <FiActivity className="h-6 w-6 text-orange-600" />
              <span className="text-sm text-gray-600">Total Sessions</span>
            </div>
            <div className="text-3xl font-bold text-orange-600">
              {statistics.totalSessions || 0}
            </div>
          </div>
        </div>

        {/* Additional Statistics */}
        {statistics.bestStudyDay && (
          <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20 mb-6">
            <h3 className="text-xl font-semibold text-gray-900 mb-4">Best Study Day</h3>
            <p className="text-lg text-gray-700">{statistics.bestStudyDay}</p>
          </div>
        )}

        {statistics.currentStreak !== undefined && (
          <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20 mb-6">
            <h3 className="text-xl font-semibold text-gray-900 mb-4">Current Streak</h3>
            <div className="text-4xl font-bold text-orange-600">{statistics.currentStreak} days</div>
          </div>
        )}

        {/* Daily Statistics Table */}
        {statistics.dailyStatistics && statistics.dailyStatistics.length > 0 && (
          <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
            <h3 className="text-xl font-semibold text-gray-900 mb-4">Daily Statistics (Last 30 Days)</h3>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left py-2 px-4">Date</th>
                    <th className="text-right py-2 px-4">Hours</th>
                    <th className="text-right py-2 px-4">Chapters</th>
                    <th className="text-right py-2 px-4">Sessions</th>
                  </tr>
                </thead>
                <tbody>
                  {statistics.dailyStatistics.map((day, index) => (
                    <tr key={index} className="border-b hover:bg-gray-50">
                      <td className="py-2 px-4">{day.date}</td>
                      <td className="text-right py-2 px-4">{day.hoursStudied?.toFixed(1) || 0}</td>
                      <td className="text-right py-2 px-4">{day.chaptersCompleted || 0}</td>
                      <td className="text-right py-2 px-4">{day.sessionsCount || 0}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default StatisticsPage;

