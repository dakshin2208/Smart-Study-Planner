import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { studyPlanService } from '../services/studyPlanService';
import SubjectCard from '../components/SubjectCard';
import ProgressBar from '../components/ProgressBar';
import { FiArrowLeft, FiTrendingUp, FiBook, FiClock } from 'react-icons/fi';

const ProgressPage = () => {
  const { planId } = useParams();
  const navigate = useNavigate();
  const [progress, setProgress] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (planId) {
      loadProgress();
    }
  }, [planId]);

  const loadProgress = async () => {
    try {
      setLoading(true);
      const data = await studyPlanService.getProgress(parseInt(planId));
      setProgress(data);
      setError(null);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load progress');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading progress...</p>
        </div>
      </div>
    );
  }

  if (error || !progress) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <p className="text-red-600 mb-4">{error || 'Progress not found'}</p>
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
      <div className="max-w-6xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <button
            onClick={() => navigate(`/dashboard/${planId}`)}
            className="flex items-center gap-2 text-indigo-600 hover:text-indigo-800 mb-4 transition-colors font-medium"
          >
            <FiArrowLeft className="h-5 w-5" />
            Back to Dashboard
          </button>
          <h1 className="text-4xl font-bold bg-gradient-to-r from-indigo-600 to-purple-600 bg-clip-text text-transparent mb-2">
            Study Progress
          </h1>
          <p className="text-gray-600 text-lg">Track your progress across all subjects</p>
        </div>

        {/* Overall Progress Card */}
        <div className="bg-white/80 backdrop-blur-sm rounded-2xl shadow-xl p-8 mb-6 border border-white/20">
          <div className="flex items-center gap-3 mb-6">
            <div className="p-3 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl">
              <FiTrendingUp className="h-8 w-8 text-white" />
            </div>
            <h2 className="text-2xl font-semibold text-gray-900">Overall Progress</h2>
          </div>
          
          <div className="mb-8">
            <ProgressBar 
              progress={progress.overallProgress} 
              label="Overall Completion"
              size="lg"
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="bg-indigo-50 rounded-lg p-6 text-center">
              <FiBook className="h-8 w-8 text-indigo-600 mx-auto mb-2" />
              <div className="text-3xl font-bold text-indigo-600 mb-1">
                {progress.completedChapters}
              </div>
              <div className="text-sm text-gray-600">Completed Chapters</div>
            </div>
            
            <div className="bg-orange-50 rounded-lg p-6 text-center">
              <FiBook className="h-8 w-8 text-orange-600 mx-auto mb-2" />
              <div className="text-3xl font-bold text-orange-600 mb-1">
                {progress.remainingChapters}
              </div>
              <div className="text-sm text-gray-600">Remaining Chapters</div>
            </div>
            
            <div className="bg-green-50 rounded-lg p-6 text-center">
              <FiClock className="h-8 w-8 text-green-600 mx-auto mb-2" />
              <div className="text-3xl font-bold text-green-600 mb-1">
                {progress.completedHours.toFixed(1)}
              </div>
              <div className="text-sm text-gray-600">Completed Hours</div>
            </div>
            
            <div className="bg-red-50 rounded-lg p-6 text-center">
              <FiClock className="h-8 w-8 text-red-600 mx-auto mb-2" />
              <div className="text-3xl font-bold text-red-600 mb-1">
                {progress.remainingHours.toFixed(1)}
              </div>
              <div className="text-sm text-gray-600">Remaining Hours</div>
            </div>
          </div>
        </div>

        {/* Subject-wise Progress */}
        <div className="bg-white/80 backdrop-blur-sm rounded-2xl shadow-xl p-8 border border-white/20">
          <div className="flex items-center gap-3 mb-6">
            <div className="p-3 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-xl">
              <FiBook className="h-8 w-8 text-white" />
            </div>
            <h2 className="text-2xl font-semibold text-gray-900">Subject-wise Progress</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {progress.subjectProgress.map((subject) => (
              <SubjectCard key={subject.subjectId} subject={subject} />
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProgressPage;

