import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { studyPlanService } from '../services/studyPlanService';
import { authService } from '../services/authService';
import { FiPlus, FiX, FiBook } from 'react-icons/fi';

const PlanCreationPage = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const user = authService.getUser();
  
  const [formData, setFormData] = useState({
    userId: user?.id || null,
    examDate: '',
    dailyStudyHours: 4,
    subjects: [],
  });

  useEffect(() => {
    if (user?.id) {
      setFormData(prev => ({ ...prev, userId: user.id }));
    }
  }, [user]);

  const [newSubject, setNewSubject] = useState({
    name: '',
    totalChapters: 1,
    hoursPerChapter: 2,
  });

  const handleAddSubject = () => {
    if (newSubject.name.trim() && newSubject.totalChapters > 0 && newSubject.hoursPerChapter > 0) {
      setFormData({
        ...formData,
        subjects: [...formData.subjects, { ...newSubject }],
      });
      setNewSubject({ name: '', totalChapters: 1, hoursPerChapter: 2 });
    }
  };

  const handleRemoveSubject = (index) => {
    setFormData({
      ...formData,
      subjects: formData.subjects.filter((_, i) => i !== index),
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setLoading(true);

    if (formData.subjects.length === 0) {
      setError('Please add at least one subject');
      setLoading(false);
      return;
    }

    if (!formData.userId) {
      setError('User not authenticated. Please login again.');
      setLoading(false);
      return;
    }

    try {
      const request = {
        userId: formData.userId,
        examDate: formData.examDate,
        dailyStudyHours: formData.dailyStudyHours,
        subjects: formData.subjects,
      };

      const response = await studyPlanService.createStudyPlan(request);
      navigate(`/dashboard/${response.id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create study plan. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-[calc(100vh-4rem)] bg-gradient-to-br from-indigo-50 via-purple-50 to-pink-50 py-8 px-4 sm:px-6 lg:px-8">
      <div className="max-w-3xl mx-auto">
        <div className="bg-white/80 backdrop-blur-sm rounded-2xl shadow-2xl p-8 border border-white/20">
          <div className="text-center mb-8">
            <div className="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-2xl shadow-lg mb-4 transform hover:scale-110 transition-transform">
              <FiBook className="h-8 w-8 text-white" />
            </div>
            <h1 className="text-4xl font-bold bg-gradient-to-r from-indigo-600 to-purple-600 bg-clip-text text-transparent mb-2">
              Create Your Study Plan
            </h1>
            <p className="mt-2 text-gray-600 text-lg">Plan your study schedule and stay on track</p>
          </div>

          {error && (
            <div className="mb-6 bg-red-50 border-l-4 border-red-500 text-red-700 px-4 py-3 rounded-lg animate-shake">
              <p className="font-medium">{error}</p>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label htmlFor="examDate" className="block text-sm font-medium text-gray-700 mb-2">
                  Exam Date
                </label>
                <input
                  type="date"
                  id="examDate"
                  required
                  min={new Date().toISOString().split('T')[0]}
                  value={formData.examDate}
                  onChange={(e) => setFormData({ ...formData, examDate: e.target.value })}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>

              <div>
                <label htmlFor="dailyStudyHours" className="block text-sm font-medium text-gray-700 mb-2">
                  Daily Study Hours
                </label>
                <input
                  type="number"
                  id="dailyStudyHours"
                  required
                  min="1"
                  max="24"
                  step="0.5"
                  value={formData.dailyStudyHours}
                  onChange={(e) => setFormData({ ...formData, dailyStudyHours: parseFloat(e.target.value) })}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                />
              </div>
            </div>

            <div className="border-t pt-6">
              <h2 className="text-xl font-semibold text-gray-900 mb-4">Subjects</h2>
              
              <div className="space-y-4 mb-4">
                {formData.subjects.map((subject, index) => (
                  <div key={index} className="flex items-center justify-between bg-gray-50 p-4 rounded-lg">
                    <div className="flex-1">
                      <span className="font-medium text-gray-900">{subject.name}</span>
                      <span className="text-gray-600 ml-2">
                        ({subject.totalChapters} chapters, {subject.hoursPerChapter}h each)
                      </span>
                    </div>
                    <button
                      type="button"
                      onClick={() => handleRemoveSubject(index)}
                      className="text-red-600 hover:text-red-800"
                    >
                      <FiX className="h-5 w-5" />
                    </button>
                  </div>
                ))}
              </div>

              <div className="bg-gray-50 p-4 rounded-lg space-y-4">
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Subject Name
                    </label>
                    <input
                      type="text"
                      value={newSubject.name}
                      onChange={(e) => setNewSubject({ ...newSubject, name: e.target.value })}
                      placeholder="e.g., Mathematics"
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                    />
                  </div>

                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Total Chapters
                    </label>
                    <input
                      type="number"
                      min="1"
                      value={newSubject.totalChapters}
                      onChange={(e) => setNewSubject({ ...newSubject, totalChapters: parseInt(e.target.value) || 1 })}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                    />
                  </div>

                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Hours per Chapter
                    </label>
                    <input
                      type="number"
                      min="0.5"
                      step="0.5"
                      value={newSubject.hoursPerChapter}
                      onChange={(e) => setNewSubject({ ...newSubject, hoursPerChapter: parseFloat(e.target.value) || 1 })}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                    />
                  </div>
                </div>

                <button
                  type="button"
                  onClick={handleAddSubject}
                  className="w-full flex items-center justify-center gap-2 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors"
                >
                  <FiPlus className="h-5 w-5" />
                  Add Subject
                </button>
              </div>
            </div>

            <button
              type="submit"
              disabled={loading || formData.subjects.length === 0}
              className="w-full py-4 px-4 bg-gradient-to-r from-indigo-600 to-purple-600 text-white font-semibold rounded-xl hover:from-indigo-700 hover:to-purple-700 disabled:from-gray-400 disabled:to-gray-500 disabled:cursor-not-allowed transition-all transform hover:scale-[1.02] active:scale-[0.98] shadow-lg"
            >
              {loading ? (
                <span className="flex items-center justify-center">
                  <svg className="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                  </svg>
                  Creating Plan...
                </span>
              ) : (
                'Create Study Plan'
              )}
            </button>
          </form>
        </div>
      </div>
      <style>{`
        @keyframes shake {
          0%, 100% { transform: translateX(0); }
          25% { transform: translateX(-10px); }
          75% { transform: translateX(10px); }
        }
        .animate-shake {
          animation: shake 0.5s;
        }
      `}</style>
    </div>
  );
};

export default PlanCreationPage;

