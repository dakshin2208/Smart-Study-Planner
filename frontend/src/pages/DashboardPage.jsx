import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { studyPlanService } from '../services/studyPlanService';
import { revisionService } from '../services/revisionService';
import { streakService } from '../services/streakService';
import { authService } from '../services/authService';
import DailyScheduleCard from '../components/DailyScheduleCard';
import SubjectCard from '../components/SubjectCard';
import ProgressBar from '../components/ProgressBar';
import ReminderBanner from '../components/ReminderBanner';
import ExamCountdown from '../components/ExamCountdown';
import StudyTimer from '../components/StudyTimer';
import StreakCard from '../components/StreakCard';
import RevisionList from '../components/RevisionList';
import { FiCalendar, FiTrendingUp, FiBookOpen, FiArrowRight, FiRefreshCw } from 'react-icons/fi';
import { format } from 'date-fns';

const DashboardPage = () => {
  const { planId } = useParams();
  const navigate = useNavigate();
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [completingChapter, setCompletingChapter] = useState(null);
  const [revisions, setRevisions] = useState([]);
  const [streak, setStreak] = useState(null);
  const [firstScheduleId, setFirstScheduleId] = useState(null);

  useEffect(() => {
    if (planId) {
      loadDashboard();
      loadRevisions();
      loadStreak();
    }
  }, [planId]);

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const data = await studyPlanService.getDashboard(parseInt(planId));
      setDashboard(data);
      if (data.todaySchedules && data.todaySchedules.length > 0) {
        setFirstScheduleId(data.todaySchedules[0].id);
      }
      setError(null);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load dashboard');
    } finally {
      setLoading(false);
    }
  };

  const loadRevisions = async () => {
    try {
      const data = await revisionService.getPendingRevisions(parseInt(planId));
      setRevisions(data);
    } catch (err) {
      console.error('Failed to load revisions:', err);
    }
  };

  const loadStreak = async () => {
    try {
      const user = authService.getUser();
      if (user) {
        const data = await streakService.getStreak(parseInt(planId), user.id);
        setStreak(data);
      }
    } catch (err) {
      console.error('Failed to load streak:', err);
    }
  };

  const handleRevisionComplete = async (revisionId) => {
    try {
      await revisionService.completeRevision(revisionId);
      await loadRevisions();
      await loadDashboard();
    } catch (err) {
      alert('Failed to complete revision');
    }
  };

  const handleTimerComplete = async () => {
    await loadDashboard();
    await loadStreak();
  };

  const handleMarkComplete = async (chapterId) => {
    try {
      setCompletingChapter(chapterId);
      await studyPlanService.markChapterComplete(chapterId);
      await loadDashboard(); // Refresh dashboard
    } catch (err) {
      alert('Failed to mark chapter as complete. Please try again.');
    } finally {
      setCompletingChapter(null);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading dashboard...</p>
        </div>
      </div>
    );
  }

  if (error || !dashboard) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <p className="text-red-600 mb-4">{error || 'Dashboard not found'}</p>
          <button
            onClick={() => navigate('/create-plan')}
            className="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
          >
            Create New Plan
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-[calc(100vh-4rem)] bg-gradient-to-br from-indigo-50 via-purple-50 to-pink-50 py-6 px-4 sm:px-6 lg:px-8">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-4xl font-bold bg-gradient-to-r from-indigo-600 to-purple-600 bg-clip-text text-transparent mb-2">
            Study Dashboard
          </h1>
          <div className="flex items-center gap-2 text-gray-600 text-lg">
            <FiCalendar className="h-5 w-5 text-indigo-600" />
            <span>{format(new Date(dashboard.date), 'EEEE, MMMM d, yyyy')}</span>
          </div>
        </div>

        {/* Exam Countdown */}
        <ExamCountdown countdown={dashboard.countdown} />

        {/* Reminder Banner */}
        <ReminderBanner reminder={dashboard.reminder} />

        {/* Timer and Streak Row */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
          {firstScheduleId && (
            <StudyTimer
              dailyScheduleId={firstScheduleId}
              planId={parseInt(planId)}
              onComplete={handleTimerComplete}
            />
          )}
          <StreakCard streak={streak} />
        </div>

        {/* Progress Overview */}
        <div className="bg-white/80 backdrop-blur-sm rounded-2xl shadow-xl p-6 mb-6 border border-white/20">
          <div className="flex items-center gap-3 mb-4">
            <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg">
              <FiTrendingUp className="h-6 w-6 text-white" />
            </div>
            <h2 className="text-2xl font-semibold text-gray-900">Overall Progress</h2>
          </div>
          
          <div className="mb-6">
            <ProgressBar 
              progress={dashboard.progressStats.overallProgress} 
              label="Overall Completion"
              size="lg"
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div className="bg-indigo-50 rounded-lg p-4">
              <div className="text-sm text-gray-600 mb-1">Completed Chapters</div>
              <div className="text-2xl font-bold text-indigo-600">
                {dashboard.progressStats.completedChapters} / {dashboard.progressStats.totalChapters}
              </div>
            </div>
            <div className="bg-green-50 rounded-lg p-4">
              <div className="text-sm text-gray-600 mb-1">Completed Hours</div>
              <div className="text-2xl font-bold text-green-600">
                {dashboard.progressStats.completedHours.toFixed(1)}h
              </div>
            </div>
            <div className="bg-orange-50 rounded-lg p-4">
              <div className="text-sm text-gray-600 mb-1">Remaining Hours</div>
              <div className="text-2xl font-bold text-orange-600">
                {dashboard.progressStats.remainingHours.toFixed(1)}h
              </div>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6">
          {/* Today's Schedule */}
          <div className="lg:col-span-2 bg-white/80 backdrop-blur-sm rounded-2xl shadow-xl p-6 border border-white/20">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg">
                  <FiBookOpen className="h-6 w-6 text-white" />
                </div>
                <h2 className="text-2xl font-semibold text-gray-900">Today's Schedule</h2>
              </div>
            </div>

            {dashboard.todaySchedules.length === 0 ? (
              <div className="text-center py-8 text-gray-500">
                <p>No study sessions scheduled for today.</p>
                <p className="text-sm mt-2">Take a break or review previous chapters!</p>
              </div>
            ) : (
              <div className="space-y-4">
                {dashboard.todaySchedules.map((schedule) => (
                  <DailyScheduleCard
                    key={schedule.id}
                    schedule={schedule}
                    onMarkComplete={handleMarkComplete}
                    isLoading={completingChapter === schedule.chapterId}
                  />
                ))}
              </div>
            )}
          </div>

          {/* Revisions */}
          <div className="lg:col-span-1">
            <div className="mb-4">
              <button
                onClick={() => navigate(`/revisions/${planId}`)}
                className="text-indigo-600 hover:text-indigo-800 flex items-center gap-1 text-sm mb-2"
              >
                <FiRefreshCw className="h-4 w-4" />
                View All Revisions
              </button>
            </div>
            <RevisionList revisions={revisions} onComplete={handleRevisionComplete} />
          </div>
        </div>

        {/* Subject Progress */}
        <div className="bg-white/80 backdrop-blur-sm rounded-2xl shadow-xl p-6 border border-white/20">
          <div className="flex items-center justify-between mb-4">
            <div className="flex items-center gap-3">
              <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg">
                <FiTrendingUp className="h-6 w-6 text-white" />
              </div>
              <h2 className="text-2xl font-semibold text-gray-900">Subject Progress</h2>
            </div>
            <div className="flex gap-2">
              <button
                onClick={() => navigate(`/statistics/${planId}`)}
                className="text-indigo-600 hover:text-indigo-800 flex items-center gap-1 text-sm"
              >
                Statistics
              </button>
              <button
                onClick={() => navigate(`/progress/${planId}`)}
                className="text-indigo-600 hover:text-indigo-800 flex items-center gap-1 text-sm"
              >
                View Details
                <FiArrowRight className="h-4 w-4" />
              </button>
            </div>
          </div>

          <div className="space-y-4">
            {dashboard.progressStats.subjectProgress.map((subject) => (
              <SubjectCard key={subject.subjectId} subject={subject} />
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default DashboardPage;

