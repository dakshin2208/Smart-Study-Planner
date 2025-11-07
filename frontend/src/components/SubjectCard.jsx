import React from 'react';
import ProgressBar from './ProgressBar';

const SubjectCard = ({ subject }) => {
  return (
    <div className="bg-white/90 backdrop-blur-sm rounded-xl shadow-lg p-6 hover:shadow-xl transition-all transform hover:scale-[1.02] border border-gray-100">
      <div className="flex justify-between items-start mb-4">
        <h3 className="text-lg font-semibold text-gray-900">{subject.subjectName}</h3>
        <span className="text-2xl font-bold text-indigo-600">
          {subject.progressPercentage.toFixed(0)}%
        </span>
      </div>
      
      <ProgressBar progress={subject.progressPercentage} size="sm" showPercentage={false} />
      
      <div className="mt-4 flex justify-between text-sm text-gray-600">
        <span>{subject.completedChapters} / {subject.totalChapters} chapters completed</span>
      </div>
    </div>
  );
};

export default SubjectCard;

