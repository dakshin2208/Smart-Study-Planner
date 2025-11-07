import React, { useState, useEffect } from 'react';
import { timerService } from '../services/timerService';
import { FiPlay, FiPause, FiSquare, FiClock } from 'react-icons/fi';

const StudyTimer = ({ dailyScheduleId, planId, onComplete }) => {
  const [timer, setTimer] = useState(null);
  const [remainingSeconds, setRemainingSeconds] = useState(0);
  const [isRunning, setIsRunning] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadActiveTimer();
    const interval = setInterval(() => {
      if (isRunning && remainingSeconds > 0) {
        setRemainingSeconds((prev) => Math.max(0, prev - 1));
      } else if (isRunning && remainingSeconds === 0) {
        handleComplete();
      }
    }, 1000);

    return () => clearInterval(interval);
  }, [isRunning, remainingSeconds]);

  const loadActiveTimer = async () => {
    try {
      const activeTimer = await timerService.getActiveTimer(planId);
      if (activeTimer && activeTimer.dailyScheduleId === dailyScheduleId) {
        setTimer(activeTimer);
        setRemainingSeconds(activeTimer.remainingSeconds || 0);
        setIsRunning(activeTimer.status === 'ACTIVE');
      }
    } catch (error) {
      console.error('Failed to load active timer:', error);
    }
  };

  const handleStart = async () => {
    try {
      setLoading(true);
      const newTimer = await timerService.startTimer(dailyScheduleId, 25);
      setTimer(newTimer);
      setRemainingSeconds(newTimer.remainingSeconds || 1500);
      setIsRunning(true);
    } catch (error) {
      alert('Failed to start timer');
    } finally {
      setLoading(false);
    }
  };

  const handlePause = async () => {
    try {
      setLoading(true);
      await timerService.pauseTimer(timer.id);
      setIsRunning(false);
      await loadActiveTimer();
    } catch (error) {
      alert('Failed to pause timer');
    } finally {
      setLoading(false);
    }
  };

  const handleResume = async () => {
    try {
      setLoading(true);
      await timerService.resumeTimer(timer.id);
      setIsRunning(true);
      await loadActiveTimer();
    } catch (error) {
      alert('Failed to resume timer');
    } finally {
      setLoading(false);
    }
  };

  const handleComplete = async () => {
    try {
      setLoading(true);
      if (timer) {
        await timerService.completeTimer(timer.id);
      }
      setTimer(null);
      setIsRunning(false);
      setRemainingSeconds(0);
      if (onComplete) onComplete();
    } catch (error) {
      alert('Failed to complete timer');
    } finally {
      setLoading(false);
    }
  };

  const formatTime = (seconds) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
  };

  const progress = timer ? (1 - remainingSeconds / (timer.durationMinutes * 60)) * 100 : 0;

  return (
    <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
      <div className="flex items-center gap-3 mb-4">
        <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg">
          <FiClock className="h-5 w-5 text-white" />
        </div>
        <h3 className="text-lg font-semibold text-gray-900">Study Timer</h3>
      </div>

      <div className="text-center mb-6">
        <div className="relative inline-block">
          <svg className="transform -rotate-90 w-32 h-32">
            <circle
              cx="64"
              cy="64"
              r="56"
              stroke="currentColor"
              strokeWidth="8"
              fill="transparent"
              className="text-gray-200"
            />
            <circle
              cx="64"
              cy="64"
              r="56"
              stroke="currentColor"
              strokeWidth="8"
              fill="transparent"
              strokeDasharray={`${2 * Math.PI * 56}`}
              strokeDashoffset={`${2 * Math.PI * 56 * (1 - progress / 100)}`}
              className="text-indigo-600 transition-all duration-1000"
            />
          </svg>
          <div className="absolute inset-0 flex items-center justify-center">
            <span className="text-3xl font-bold text-gray-900">
              {formatTime(remainingSeconds)}
            </span>
          </div>
        </div>
      </div>

      <div className="flex justify-center gap-2">
        {!timer ? (
          <button
            onClick={handleStart}
            disabled={loading}
            className="px-6 py-2 bg-gradient-to-r from-indigo-500 to-purple-600 text-white rounded-lg hover:from-indigo-600 hover:to-purple-700 disabled:opacity-50 flex items-center gap-2 transition-all"
          >
            <FiPlay className="h-4 w-4" />
            Start
          </button>
        ) : isRunning ? (
          <>
            <button
              onClick={handlePause}
              disabled={loading}
              className="px-6 py-2 bg-yellow-500 text-white rounded-lg hover:bg-yellow-600 disabled:opacity-50 flex items-center gap-2 transition-all"
            >
              <FiPause className="h-4 w-4" />
              Pause
            </button>
            <button
              onClick={handleComplete}
              disabled={loading}
              className="px-6 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 disabled:opacity-50 flex items-center gap-2 transition-all"
            >
              <FiSquare className="h-4 w-4" />
              Stop
            </button>
          </>
        ) : (
          <>
            <button
              onClick={handleResume}
              disabled={loading}
              className="px-6 py-2 bg-green-500 text-white rounded-lg hover:bg-green-600 disabled:opacity-50 flex items-center gap-2 transition-all"
            >
              <FiPlay className="h-4 w-4" />
              Resume
            </button>
            <button
              onClick={handleComplete}
              disabled={loading}
              className="px-6 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 disabled:opacity-50 flex items-center gap-2 transition-all"
            >
              <FiSquare className="h-4 w-4" />
              Stop
            </button>
          </>
        )}
      </div>
    </div>
  );
};

export default StudyTimer;

