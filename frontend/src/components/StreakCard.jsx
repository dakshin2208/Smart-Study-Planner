import React from 'react';
import { FiZap } from 'react-icons/fi';

const StreakCard = ({ streak }) => {
  if (!streak) {
    return (
      <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
        <div className="flex items-center gap-3 mb-4">
          <div className="p-2 bg-gradient-to-br from-orange-500 to-red-500 rounded-lg">
            <FiZap className="h-5 w-5 text-white" />
          </div>
          <h3 className="text-lg font-semibold text-gray-900">Study Streak</h3>
        </div>
        <div className="text-center py-4">
          <p className="text-gray-600">Start studying to build your streak!</p>
        </div>
      </div>
    );
  }

  const { currentStreak, longestStreak, totalStudyDays, motivationalMessage } = streak;

  return (
    <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
      <div className="flex items-center gap-3 mb-4">
        <div className="p-2 bg-gradient-to-br from-orange-500 to-red-500 rounded-lg">
          <FiZap className="h-5 w-5 text-white" />
        </div>
        <h3 className="text-lg font-semibold text-gray-900">Study Streak</h3>
      </div>

      <div className="text-center mb-4">
        <div className="text-5xl font-bold bg-gradient-to-r from-orange-500 to-red-500 bg-clip-text text-transparent mb-2">
          {currentStreak}
        </div>
        <p className="text-sm text-gray-600">day{currentStreak !== 1 ? 's' : ''} streak</p>
      </div>

      <div className="grid grid-cols-2 gap-4 mb-4">
        <div className="bg-orange-50 rounded-lg p-3 text-center">
          <div className="text-2xl font-bold text-orange-600">{longestStreak}</div>
          <div className="text-xs text-gray-600">Longest</div>
        </div>
        <div className="bg-blue-50 rounded-lg p-3 text-center">
          <div className="text-2xl font-bold text-blue-600">{totalStudyDays}</div>
          <div className="text-xs text-gray-600">Total Days</div>
        </div>
      </div>

      <div className="bg-gradient-to-r from-orange-50 to-red-50 rounded-lg p-3 text-center">
        <p className="text-sm font-medium text-gray-700">{motivationalMessage}</p>
      </div>
    </div>
  );
};

export default StreakCard;

