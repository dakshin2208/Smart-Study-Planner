import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { revisionService } from '../services/revisionService';
import RevisionCard from '../components/RevisionCard';
import { FiArrowLeft, FiRefreshCw, FiCalendar } from 'react-icons/fi';

const RevisionsPage = () => {
  const { planId } = useParams();
  const navigate = useNavigate();
  const [pendingRevisions, setPendingRevisions] = useState([]);
  const [upcomingRevisions, setUpcomingRevisions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (planId) {
      loadRevisions();
    }
  }, [planId]);

  const loadRevisions = async () => {
    try {
      setLoading(true);
      const [pending, upcoming] = await Promise.all([
        revisionService.getPendingRevisions(parseInt(planId)),
        revisionService.getUpcomingRevisions(parseInt(planId)),
      ]);
      setPendingRevisions(pending);
      setUpcomingRevisions(upcoming);
      setError(null);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load revisions');
    } finally {
      setLoading(false);
    }
  };

  const handleComplete = async (revisionId) => {
    try {
      await revisionService.completeRevision(revisionId);
      await loadRevisions();
    } catch (err) {
      alert('Failed to complete revision');
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading revisions...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <p className="text-red-600 mb-4">{error}</p>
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
            Revision Schedule
          </h1>
          <p className="text-gray-600 text-lg">Manage your spaced repetition reviews</p>
        </div>

        {/* Pending Revisions */}
        <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20 mb-6">
          <div className="flex items-center gap-3 mb-4">
            <div className="p-2 bg-gradient-to-br from-red-500 to-orange-500 rounded-lg">
              <FiRefreshCw className="h-5 w-5 text-white" />
            </div>
            <h2 className="text-2xl font-semibold text-gray-900">Pending Revisions</h2>
            <span className="ml-auto px-3 py-1 bg-red-100 text-red-700 text-sm font-semibold rounded-full">
              {pendingRevisions.length}
            </span>
          </div>
          {pendingRevisions.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              <p>No pending revisions. Great job staying on top of your studies!</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {pendingRevisions.map((revision) => (
                <RevisionCard key={revision.id} revision={revision} onComplete={handleComplete} />
              ))}
            </div>
          )}
        </div>

        {/* Upcoming Revisions */}
        <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
          <div className="flex items-center gap-3 mb-4">
            <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg">
              <FiCalendar className="h-5 w-5 text-white" />
            </div>
            <h2 className="text-2xl font-semibold text-gray-900">Upcoming Revisions</h2>
            <span className="ml-auto px-3 py-1 bg-indigo-100 text-indigo-700 text-sm font-semibold rounded-full">
              {upcomingRevisions.length}
            </span>
          </div>
          {upcomingRevisions.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              <p>No upcoming revisions scheduled.</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {upcomingRevisions.map((revision) => (
                <RevisionCard key={revision.id} revision={revision} onComplete={handleComplete} />
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default RevisionsPage;

