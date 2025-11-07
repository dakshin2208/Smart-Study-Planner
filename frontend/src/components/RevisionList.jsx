import React from 'react';
import RevisionCard from './RevisionCard';
import { FiRefreshCw } from 'react-icons/fi';

const RevisionList = ({ revisions, onComplete }) => {
  if (!revisions || revisions.length === 0) {
    return (
      <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
        <div className="flex items-center gap-3 mb-4">
          <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg">
            <FiRefreshCw className="h-5 w-5 text-white" />
          </div>
          <h3 className="text-lg font-semibold text-gray-900">Revisions</h3>
        </div>
        <div className="text-center py-4 text-gray-600">
          <p>No pending revisions. Great job staying on top of your studies!</p>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white/80 backdrop-blur-sm rounded-xl shadow-lg p-6 border border-white/20">
      <div className="flex items-center gap-3 mb-4">
        <div className="p-2 bg-gradient-to-br from-indigo-500 to-purple-600 rounded-lg">
          <FiRefreshCw className="h-5 w-5 text-white" />
        </div>
        <h3 className="text-lg font-semibold text-gray-900">Pending Revisions</h3>
        <span className="ml-auto px-3 py-1 bg-red-100 text-red-700 text-sm font-semibold rounded-full">
          {revisions.length}
        </span>
      </div>
      <div className="space-y-3 max-h-96 overflow-y-auto">
        {revisions.map((revision) => (
          <RevisionCard key={revision.id} revision={revision} onComplete={onComplete} />
        ))}
      </div>
    </div>
  );
};

export default RevisionList;

