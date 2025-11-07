import React from 'react';

const ProgressBar = ({ 
  progress, 
  label, 
  showPercentage = true,
  size = 'md'
}) => {
  const heightClass = {
    sm: 'h-2',
    md: 'h-4',
    lg: 'h-6',
  }[size];

  const clampedProgress = Math.min(Math.max(progress, 0), 100);

  return (
    <div className="w-full">
      {label && (
        <div className="flex justify-between items-center mb-2">
          <span className="text-sm font-medium text-gray-700">{label}</span>
          {showPercentage && (
            <span className="text-sm text-gray-600">{clampedProgress.toFixed(1)}%</span>
          )}
        </div>
      )}
      <div className={`w-full bg-gray-200 rounded-full overflow-hidden ${heightClass}`}>
        <div
          className={`h-full bg-gradient-to-r from-indigo-500 to-purple-600 transition-all duration-500 ${heightClass}`}
          style={{ width: `${clampedProgress}%` }}
        />
      </div>
    </div>
  );
};

export default ProgressBar;

