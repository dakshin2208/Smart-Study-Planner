import React, { useState, useEffect } from 'react';
import { getLatestPlan } from '../services/api';
import { FaCalendarDay, FaClock, FaBookOpen, FaMagic } from 'react-icons/fa';

interface Task {
  subject: { name: string };
  chapter: { name: string };
  scheduledHours: number;
  version: number;
  isFallback: boolean;
}

interface DailyPlan {
  date: string;
  tasks: Task[];
}

interface AIStudyPlanProps {
  studyPlanId: number;
}

const AIStudyPlan: React.FC<AIStudyPlanProps> = ({ studyPlanId }) => {
  const [plan, setPlan] = useState<DailyPlan[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [version, setVersion] = useState<number | null>(null);
  const [isFallback, setIsFallback] = useState(false);

  useEffect(() => {
    fetchLatestPlan();
  }, [studyPlanId]);

  const fetchLatestPlan = async () => {
    setLoading(true);
    try {
      const data = await getLatestPlan(studyPlanId);
      processPlanData(data);
    } catch (err) {
      console.error("Failed to fetch plan:", err);
    } finally {
      setLoading(false);
    }
  };

  const processPlanData = (data: any[]) => {
    try {
      if (!data || data.length === 0) {
        setPlan([]);
        setVersion(null);
        setIsFallback(false);
        return;
      }

      const grouped: { [key: string]: Task[] } = {};
      let latestVer = 0;
      let anyFallback = false;

      data.forEach((item: any) => {
        if (!item || !item.date) return;
        const date = item.date;
        if (!grouped[date]) grouped[date] = [];
        grouped[date].push(item);
        if (item.version > latestVer) latestVer = item.version;
        if (item.isFallback) anyFallback = true;
      });

      const formattedPlan = Object.keys(grouped).sort().map(date => ({
        date,
        tasks: grouped[date]
      }));

      setPlan(formattedPlan);
      setVersion(latestVer);
      setIsFallback(anyFallback);
    } catch (err) {
      console.error("Error processing plan data:", err);
      setError("Failed to load study plan correctly.");
    }
  };

  const isToday = (dateString: string) => {
    const today = new Date().toISOString().split('T')[0];
    return dateString === today;
  };

  if (loading && plan.length === 0) {
    return (
      <div className="space-y-4 animate-pulse">
        {[1, 2, 3].map(i => (
          <div key={i} className="h-32 bg-slate-100 rounded-[32px]" />
        ))}
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-3 px-2">
        {version && (
          <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest bg-white border border-slate-100 px-3 py-1 rounded-full">
            Version {version}
          </span>
        )}
        {plan.length > 0 && (
          <span className={`text-[10px] font-bold uppercase tracking-widest px-3 py-1 rounded-full border ${
            isFallback ? 'bg-amber-50 text-amber-600 border-amber-100' : 'bg-emerald-50 text-emerald-600 border-emerald-100'
          }`}>
            {isFallback ? 'Rule-Based Fallback' : 'Gemini AI Optimized'}
          </span>
        )}
      </div>

      {plan.length > 0 ? (
        <div className="space-y-6">
          {plan.map((day, idx) => (
            <div
              key={idx}
              className={`bg-white rounded-[32px] p-6 border transition-all ${
                isToday(day.date) ? 'border-blue-300 shadow-xl shadow-blue-50' : 'border-slate-100 shadow-sm'
              }`}
            >
              <div className="flex items-center justify-between mb-6">
                <div className="flex items-center gap-3">
                  <div className={`p-2 rounded-xl ${isToday(day.date) ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-400'}`}>
                    <FaCalendarDay size={14} />
                  </div>
                  <span className="font-black text-slate-800 text-base">
                    {new Date(day.date).toLocaleDateString('en-US', {
                      weekday: 'long',
                      month: 'short',
                      day: 'numeric',
                    })}
                  </span>
                </div>
                {isToday(day.date) && (
                  <span className="bg-blue-600 text-white text-[10px] px-3 py-1 rounded-full uppercase font-black tracking-widest">
                    Today
                  </span>
                )}
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {day.tasks.map((task, tIdx) => (
                  <div key={tIdx} className="bg-slate-50 rounded-2xl p-5 border border-slate-50 group hover:border-blue-100 transition-all">
                    <div className="flex justify-between items-start mb-2">
                      <span className="text-[10px] font-bold text-blue-600 uppercase tracking-widest">
                        {task.subject.name}
                      </span>
                      <span className="text-[10px] font-bold text-slate-400 flex items-center gap-1.5">
                        <FaClock className="text-blue-400" /> {task.scheduledHours} Hours
                      </span>
                    </div>
                    <p className="font-bold text-slate-800 leading-tight">
                      {task.chapter.name}
                    </p>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="text-center py-20 bg-white rounded-[40px] border-2 border-dashed border-slate-100">
          <div className="w-16 h-16 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-6">
            <FaMagic className="text-slate-200 text-2xl" />
          </div>
          <p className="text-slate-400 font-bold uppercase tracking-widest text-xs mb-2">No active AI plan found</p>
          <p className="text-slate-300 text-sm max-w-xs mx-auto">Click "Re-Optimize" above to let Gemini build your schedule!</p>
        </div>
      )}
    </div>
  );
};

export default AIStudyPlan;
