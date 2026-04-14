import React, { useState, useEffect } from 'react';
import AIStudyPlan from '../components/AIStudyPlan';
import SubjectWizard from '../components/SubjectWizard';
import PomodoroTimer from '../components/PomodoroTimer';
import { getProgress, getCountdown, getStudyPlanDetail, markChapterComplete, reOptimizePlan, getManualTasks } from '../services/api';
import { FaGraduationCap, FaHourglassHalf, FaChartLine, FaBookOpen, FaPlus, FaCheckCircle, FaChevronRight, FaChevronDown, FaCode, FaArrowLeft, FaMagic } from 'react-icons/fa';
import { Link } from 'react-router-dom';

const Dashboard: React.FC = () => {
  const studyPlanId = 1;
  const userId = 1;
  const [stats, setStats] = useState<any>(null);
  const [countdown, setCountdown] = useState<any>(null);
  const [planDetail, setPlanDetail] = useState<any>(null);
  const [showWizard, setShowWizard] = useState(false);
  const [expandedSubject, setExpandedSubject] = useState<number | null>(null);
  const [isOptimizing, setIsOptimizing] = useState(false);
  const [manualToday, setManualToday] = useState<any[]>([]);

  const fetchData = async () => {
    try {
      const [progressData, countdownData, detailData, manualTasks] = await Promise.all([
        getProgress(studyPlanId),
        getCountdown(studyPlanId),
        getStudyPlanDetail(studyPlanId),
        getManualTasks(userId)
      ]);
      setStats(progressData);
      setCountdown(countdownData);
      setPlanDetail(detailData);
      
      const today = new Date().toISOString().split('T')[0];
      setManualToday(manualTasks.filter((t: any) => t.date === today && !t.completed));
    } catch (err) {
      console.error("Failed to fetch dashboard data:", err);
    }
  };

  useEffect(() => {
    fetchData();
  }, [studyPlanId]);

  const handleToggleChapter = async (chapterId: number) => {
    try {
      await markChapterComplete(chapterId);
      fetchData();
    } catch (err) {
      console.error("Failed to update task:", err);
    }
  };

  const handleReOptimize = async () => {
    setIsOptimizing(true);
    try {
      await reOptimizePlan(studyPlanId);
      fetchData();
    } catch (err) {
      console.error("Optimization failed:", err);
    } finally {
      setIsOptimizing(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F8FAFC] pb-12 font-outfit">
      {/* Wizard Modal */}
      {showWizard && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-md z-50 flex items-center justify-center p-4">
          <div className="w-full max-w-2xl">
            <SubjectWizard 
              studyPlanId={studyPlanId}
              onComplete={() => { setShowWizard(false); fetchData(); }}
              onCancel={() => setShowWizard(false)}
            />
          </div>
        </div>
      )}

      <nav className="bg-white shadow-sm p-4 mb-8 sticky top-0 z-40">
        <div className="max-w-7xl mx-auto flex justify-between items-center">
          <div className="flex items-center gap-6">
            <Link to="/" className="p-2.5 bg-slate-100 rounded-xl text-slate-500 hover:text-blue-600 transition-all">
              <FaArrowLeft />
            </Link>
            <div className="flex items-center gap-2">
              <div className="p-2 bg-blue-600 rounded-lg shadow-lg shadow-blue-200">
                <FaGraduationCap className="text-white text-xl" />
              </div>
              <h1 className="text-xl font-black text-slate-800 tracking-tight">AI Planner</h1>
            </div>
          </div>
          <div className="flex items-center gap-6">
            <div className="hidden md:flex gap-6 text-slate-500 text-sm font-bold">
              <span className="text-blue-600 border-b-2 border-blue-600 pb-1 cursor-pointer">Dashboard</span>
              <Link to="/interview-prep" className="hover:text-blue-600 transition-colors cursor-pointer flex items-center gap-1">
                <FaCode className="text-[10px]" /> Interview Prep
              </Link>
            </div>
            <button 
              onClick={() => setShowWizard(true)}
              className="px-5 py-2.5 bg-blue-600 text-white rounded-2xl font-black text-xs uppercase tracking-widest hover:bg-blue-700 transition-all shadow-xl shadow-blue-100"
            >
              Add Subject
            </button>
          </div>
        </div>
      </nav>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Top Stats */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">
          <div className="bg-white rounded-[32px] p-6 shadow-sm border border-slate-100 flex items-center gap-5">
            <div className="p-4 bg-blue-50 text-blue-600 rounded-[20px]">
              <FaChartLine size={24} />
            </div>
            <div className="flex-1">
              <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-1">Overall Progress</p>
              <div className="flex items-center gap-3">
                <span className="text-2xl font-black text-slate-800">{stats?.overallProgress?.toFixed(0) || 0}%</span>
                <div className="flex-1 h-2 bg-slate-100 rounded-full overflow-hidden">
                  <div className="h-full bg-blue-600 transition-all duration-1000" style={{ width: `${stats?.overallProgress || 0}%` }} />
                </div>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-[32px] p-6 shadow-sm border border-slate-100 flex items-center gap-5">
            <div className="p-4 bg-indigo-50 text-indigo-600 rounded-[20px]">
              <FaHourglassHalf size={24} />
            </div>
            <div>
              <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-1">Days to Exam</p>
              <p className="text-2xl font-black text-slate-800">{countdown?.daysRemaining || 0} Days</p>
            </div>
          </div>

          <div className="bg-white rounded-[32px] p-6 shadow-sm border border-slate-100 flex items-center gap-5">
            <div className="p-4 bg-emerald-50 text-emerald-600 rounded-[20px]">
              <FaBookOpen size={24} />
            </div>
            <div>
              <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-1">Incomplete Tasks</p>
              <p className="text-2xl font-black text-slate-800">{stats?.remainingChapters || 0} Chapters</p>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-10">
          {/* Main Plan Area */}
          <div className="lg:col-span-2 space-y-10">
            <div className="flex justify-between items-center px-2">
              <h2 className="text-2xl font-black text-slate-900 flex items-center gap-3">
                Optimization Schedule 🤖
              </h2>
              <button 
                onClick={handleReOptimize}
                disabled={isOptimizing}
                className="flex items-center gap-2 px-4 py-2 bg-blue-50 text-blue-600 rounded-xl font-bold text-xs hover:bg-blue-100 transition-all"
              >
                {isOptimizing ? 'Optimizing...' : <><FaMagic /> Re-Optimize Plan</>}
              </button>
            </div>
            
            <AIStudyPlan studyPlanId={studyPlanId} />

            {/* Manual Tasks of Today integrated if exists */}
            {manualToday.length > 0 && (
              <div className="bg-white rounded-[32px] p-8 border border-slate-100 shadow-sm">
                <h3 className="text-lg font-black text-slate-800 mb-6 flex items-center gap-2">
                  <FaPlus className="text-blue-600" /> Today's Manual Tasks
                </h3>
                <div className="space-y-3">
                  {manualToday.map((task: any) => (
                    <div key={task.id} className="p-4 bg-slate-50 rounded-2xl border border-slate-100 flex justify-between items-center">
                      <div>
                        <span className="text-[10px] font-bold text-blue-600 uppercase tracking-widest">{task.subject}</span>
                        <p className="font-bold text-slate-700">{task.topic}</p>
                      </div>
                      <Link to="/manual-planner" className="p-2 bg-white text-slate-300 hover:text-blue-600 rounded-xl shadow-sm transition-all">
                        <FaChevronRight />
                      </Link>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>

          {/* Right Sidebar */}
          <div className="space-y-8">
            <PomodoroTimer />

            <div className="bg-white rounded-[40px] p-8 shadow-sm border border-slate-100">
              <div className="flex justify-between items-center mb-8">
                <h3 className="font-black text-slate-800">My Subjects</h3>
                <span className="text-[10px] bg-slate-50 text-slate-500 px-3 py-1.5 rounded-full uppercase font-bold tracking-widest">
                  {planDetail?.subjects?.length || 0} Total
                </span>
              </div>
              
              <div className="space-y-4">
                {planDetail?.subjects?.map((subject: any) => (
                  <div key={subject.id} className="border border-slate-50 rounded-[24px] overflow-hidden transition-all">
                    <button 
                      onClick={() => setExpandedSubject(expandedSubject === subject.id ? null : subject.id)}
                      className="w-full flex items-center justify-between p-5 hover:bg-slate-50 transition-colors bg-white text-left"
                    >
                      <div className="flex items-center gap-3">
                        <div className="w-2.5 h-2.5 rounded-full bg-blue-500 shadow-lg shadow-blue-200" />
                        <span className="font-bold text-slate-700">{subject.name}</span>
                      </div>
                      {expandedSubject === subject.id ? <FaChevronDown size={14} className="text-slate-300" /> : <FaChevronRight size={14} className="text-slate-300" />}
                    </button>
                    
                    {expandedSubject === subject.id && (
                      <div className="bg-slate-50/50 p-5 pt-0 space-y-2.5">
                        {subject.chapters?.map((chapter: any) => (
                          <div 
                            key={chapter.id} 
                            className="flex items-center justify-between p-3.5 rounded-2xl bg-white border border-slate-100 shadow-sm"
                          >
                            <span className={`text-xs font-medium ${chapter.status === 'COMPLETED' ? 'text-slate-300 line-through' : 'text-slate-600'}`}>
                              {chapter.name}
                            </span>
                            <button 
                              onClick={() => handleToggleChapter(chapter.id)}
                              className={`transition-colors ${chapter.status === 'COMPLETED' ? 'text-emerald-500' : 'text-slate-200 hover:text-blue-500'}`}
                            >
                              <FaCheckCircle size={18} />
                            </button>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                ))}

                {(!planDetail?.subjects || planDetail.subjects.length === 0) && (
                  <div className="text-center py-16 px-6 border-2 border-dashed border-slate-100 rounded-[32px]">
                    <FaPlus className="text-slate-200 mx-auto text-3xl mb-4" />
                    <p className="text-xs font-bold text-slate-400 uppercase tracking-widest">No subjects yet</p>
                  </div>
                )}
              </div>
            </div>

            <div className="bg-gradient-to-br from-indigo-600 to-blue-700 rounded-[40px] p-8 text-white shadow-xl shadow-blue-200">
              <h3 className="font-black text-lg mb-3">Pro Productivity</h3>
              <p className="text-xs text-blue-100 leading-relaxed font-medium">
                Combining manual tasks with AI optimization is the secret to high-performance learning. Stay consistent!
              </p>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
};

export default Dashboard;
