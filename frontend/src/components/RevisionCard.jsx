import React from 'react';
import { FiBook, FiClock, FiCheck } from 'react-icons/fi';
import { format } from 'date-fns';

const RevisionCard = ({ revision, onComplete }) => {
  const { id, chapterName, subjectName, nextReviewDate, isOverdue, reviewCount } = revision;

  return (
    <div className={`bg-white/80 backdrop-blur-sm rounded-lg shadow-md p-4 border ${isOverdue ? 'border-red-300' : 'border-white/20'} hover:shadow-lg transition-all`}>
      <div className="flex items-start justify-between mb-2">
        <div className="flex-1">
          <div className="flex items-center gap-2 mb-1">
            <FiBook className="h-4 w-4 text-indigo-600" />
            <span className="font-semibold text-gray-900">{chapterName}</span>
          </div>
          <p className="text-sm text-gray-600">{subjectName}</p>
        </div>
        {isOverdue && (
          <span className="px-2 py-1 bg-red-100 text-red-700 text-xs font-semibold rounded">
            Overdue
          </span>
        )}
      </div>

      <div className="flex items-center justify-between mt-3">
        <div className="flex items-center gap-2 text-sm text-gray-600">
          <FiClock className="h-4 w-4" />
          <span>{format(new Date(nextReviewDate), 'MMM d, yyyy')}</span>
          <span className="text-xs text-gray-500">(Review #{reviewCount + 1})</span>
        </div>
        <button
          onClick={() => onComplete(id)}
          className="px-3 py-1 bg-green-500 text-white rounded-lg hover:bg-green-600 flex items-center gap-1 text-sm transition-colors"
        >
          <FiCheck className="h-4 w-4" />
          Complete
        </button>
      </div>
    </div>
  );
};

export default RevisionCard;

