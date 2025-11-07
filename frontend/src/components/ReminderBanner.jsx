import React, { useState } from 'react';
import { FiBell, FiX } from 'react-icons/fi';

const ReminderBanner = ({ reminder, onDismiss }) => {
  const [dismissed, setDismissed] = useState(false);

  if (!reminder.hasReminder || dismissed) {
    return null;
  }

  const handleDismiss = () => {
    setDismissed(true);
    if (onDismiss) {
      onDismiss();
    }
  };

  return (
    <div className="bg-indigo-50 border-l-4 border-indigo-500 p-4 rounded-lg mb-6">
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-3">
          <FiBell className="h-5 w-5 text-indigo-600 mt-0.5" />
          <div>
            <h4 className="text-sm font-semibold text-indigo-900 mb-1">Study Reminder</h4>
            <p className="text-sm text-indigo-700">{reminder.message}</p>
          </div>
        </div>
        <button
          onClick={handleDismiss}
          className="text-indigo-600 hover:text-indigo-800"
        >
          <FiX className="h-5 w-5" />
        </button>
      </div>
    </div>
  );
};

export default ReminderBanner;

