import React from 'react';
import { FiBook, FiClock, FiCheckCircle } from 'react-icons/fi';

const DailyScheduleCard = ({ 
  schedule, 
  onMarkComplete,
  isLoading = false 
}) => {
  const isCompleted = schedule.status === 'COMPLETED';

  return (
    <div className={`bg-white/90 backdrop-blur-sm rounded-xl shadow-lg p-6 border-l-4 transition-all hover:shadow-xl ${
      isCompleted ? 'border-green-500' : 'border-indigo-500'
    }`}>
      <div className="flex items-start justify-between">
        <div className="flex-1">
          <div className="flex items-center gap-2 mb-2">
            <FiBook className="h-5 w-5 text-indigo-600" />
            <h3 className="text-lg font-semibold text-gray-900">{schedule.chapterName}</h3>
          </div>
          
          <p className="text-gray-600 mb-3">{schedule.subjectName}</p>
          
          <div className="flex items-center gap-4 text-sm text-gray-500">
            <div className="flex items-center gap-1">
              <FiClock className="h-4 w-4" />
              <span>{schedule.scheduledHours} hours</span>
            </div>
          </div>
        </div>
        
        {!isCompleted && onMarkComplete && (
          <button
            onClick={() => onMarkComplete(schedule.chapterId)}
            disabled={isLoading}
            className="ml-4 px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 disabled:bg-gray-400 disabled:cursor-not-allowed transition-colors flex items-center gap-2"
          >
            <FiCheckCircle className="h-4 w-4" />
            Mark Complete
          </button>
        )}
        
        {isCompleted && (
          <div className="ml-4 flex items-center gap-2 text-green-600">
            <FiCheckCircle className="h-5 w-5" />
            <span className="font-medium">Completed</span>
          </div>
        )}
      </div>
    </div>
  );
};

export default DailyScheduleCard;

