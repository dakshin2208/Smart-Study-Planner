import React from 'react';
import { FiCalendar, FiAlertCircle, FiCheckCircle } from 'react-icons/fi';

const ExamCountdown = ({ countdown }) => {
  if (!countdown) return null;

  const { daysRemaining, hoursRemaining, progressPercentage, requiredDailyHours, isBehindSchedule, motivationalMessage } = countdown;

  return (
    <div className={`bg-gradient-to-r ${isBehindSchedule ? 'from-red-500 to-orange-500' : 'from-indigo-500 to-purple-600'} rounded-2xl shadow-xl p-6 text-white mb-6`}>
      <div className="flex items-start justify-between mb-4">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-white/20 rounded-lg backdrop-blur-sm">
            <FiCalendar className="h-6 w-6" />
          </div>
          <div>
            <h2 className="text-2xl font-bold">Exam Countdown</h2>
            <p className="text-white/90 text-sm">{motivationalMessage}</p>
          </div>
        </div>
        {isBehindSchedule && (
          <div className="flex items-center gap-2 bg-white/20 px-3 py-1 rounded-lg backdrop-blur-sm">
            <FiAlertCircle className="h-5 w-5" />
            <span className="text-sm font-semibold">Behind Schedule</span>
          </div>
        )}
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-4">
        <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 text-center">
          <div className="text-4xl font-bold">{daysRemaining}</div>
          <div className="text-sm text-white/90">Days Remaining</div>
        </div>
        <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 text-center">
          <div className="text-4xl font-bold">{hoursRemaining}</div>
          <div className="text-sm text-white/90">Hours Remaining</div>
        </div>
        <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 text-center">
          <div className="text-4xl font-bold">{progressPercentage.toFixed(0)}%</div>
          <div className="text-sm text-white/90">Progress</div>
        </div>
        <div className="bg-white/20 backdrop-blur-sm rounded-lg p-4 text-center">
          <div className="text-4xl font-bold">{requiredDailyHours.toFixed(1)}</div>
          <div className="text-sm text-white/90">Hours/Day Needed</div>
        </div>
      </div>

      <div className="bg-white/20 backdrop-blur-sm rounded-lg p-3">
        <div className="flex items-center justify-between mb-2">
          <span className="text-sm font-medium">Overall Progress</span>
          <span className="text-sm font-bold">{progressPercentage.toFixed(1)}%</span>
        </div>
        <div className="w-full bg-white/20 rounded-full h-3">
          <div
            className={`h-3 rounded-full transition-all duration-500 ${isBehindSchedule ? 'bg-red-300' : 'bg-white'}`}
            style={{ width: `${Math.min(100, progressPercentage)}%` }}
          />
        </div>
      </div>
    </div>
  );
};

export default ExamCountdown;

