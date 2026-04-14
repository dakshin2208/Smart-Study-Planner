import React, { useState, useEffect } from 'react';
import { 
  getInterviewTopics, 
  toggleTopicProgress, 
  getInterviewProgressSummary, 
  generateInterviewAIPlan 
} from '../services/api';
import { 
  FaLaptopCode, 
  FaDatabase, 
  FaMicrochip, 
  FaNetworkWired, 
  FaProjectDiagram, 
  FaCheckCircle, 
  FaSync, 
  FaBrain, 
  FaChevronRight,
  FaGraduationCap
} from 'react-icons/fa';
import { Link } from 'react-router-dom';

const SubjectIcons: Record<string, any> = {
  DSA: FaLaptopCode,
  DBMS: FaDatabase,
  OS: FaMicrochip,
  CN: FaNetworkWired,
  SYSTEM_DESIGN: FaProjectDiagram,
};

const SubjectLabels: Record<string, string> = {
  DSA: 'Data Structures',
  DBMS: 'DBMS',
  OS: 'Operating Systems',
  CN: 'Computer Networks',
  SYSTEM_DESIGN: 'System Design',
};

const InterviewPrep: React.FC = () => {
  const userId = 1; // Demo user
  const [activeSubject, setActiveSubject] = useState<string>('DSA');
  const [topics, setTopics] = useState<any[]>([]);
  const [summary, setSummary] = useState<any>(null);
  const [loading, setLoading] = useState(false);
  const [aiPlan, setAiPlan] = useState<any>(null);
  const [isGenerating, setIsGenerating] = useState(false);

  const fetchTopics = async () => {
    setLoading(true);
    try {
      const data = await getInterviewTopics(activeSubject);
      const summaryData = await getInterviewProgressSummary(activeSubject);
      setTopics(data);
      setSummary(summaryData);
    } catch (err) {
      console.error("Failed to fetch topics:", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTopics();
    setAiPlan(null);
  }, [activeSubject]);

  const handleToggle = async (topicId: number) => {
    try {
      await toggleTopicProgress(topicId);
      fetchTopics();
    } catch (err) {
      console.error("Failed to toggle progress:", err);
    }
  };

  const handleGenerateAI = async () => {
    setIsGenerating(true);
    try {
      const plan = await generateInterviewAIPlan(activeSubject);
      setAiPlan(plan);
    } catch (err) {
      console.error("Failed to generate AI plan:", err);
    } finally {
      setIsGenerating(false);
    }
  };

  const difficultyColor = (diff: string) => {
    switch (diff) {
      case 'EASY': return 'bg-green-50 text-green-600 border-green-100';
      case 'MEDIUM': return 'bg-yellow-50 text-yellow-600 border-yellow-100';
      case 'HARD': return 'bg-red-50 text-red-600 border-red-100';
      default: return 'bg-gray-50 text-gray-600 border-gray-100';
    }
  };

  return (
    <div className="min-h-screen bg-[#F8FAFC]">
      <nav className="bg-white shadow-sm p-4 mb-8">
        <div className="max-w-7xl mx-auto flex justify-between items-center">
          <div className="flex items-center gap-2">
            <div className="p-2 bg-blue-600 rounded-lg">
              <FaGraduationCap className="text-white text-xl" />
            </div>
            <h1 className="text-xl font-bold text-gray-800">Smart Study</h1>
          </div>
          <div className="flex items-center gap-6">
            <div className="flex gap-6 text-gray-500 text-sm font-medium">
              <Link to="/" className="hover:text-blue-600 transition-colors cursor-pointer">Dashboard</Link>
              <span className="text-blue-600 border-b-2 border-blue-600 pb-1 cursor-pointer">Interview Prep</span>
            </div>
          </div>
        </div>
      </nav>
      
      <div className="max-w-6xl mx-auto px-4 py-8">
        {/* Header section */}
        <div className="mb-10 flex flex-col md:flex-row md:items-end justify-between gap-6">
          <div>
            <h1 className="text-3xl font-black text-slate-900 mb-2">Interview Preparation</h1>
            <p className="text-slate-500 font-medium">Master key concepts with AI-curated topics and structured plans.</p>
          </div>
          <div className="flex gap-2">
            {Object.keys(SubjectIcons).map((type) => {
              const Icon = SubjectIcons[type];
              return (
                <button
                  key={type}
                  onClick={() => setActiveSubject(type)}
                  className={`p-4 rounded-2xl border transition-all flex flex-col items-center gap-2 ${
                    activeSubject === type 
                    ? 'bg-blue-600 border-blue-600 text-white shadow-lg shadow-blue-200' 
                    : 'bg-white border-slate-100 text-slate-500 hover:border-blue-200 hover:text-blue-600'
                  }`}
                >
                  <Icon size={20} />
                  <span className="text-[10px] font-bold uppercase tracking-wider">{type.replace('_', ' ')}</span>
                </button>
              );
            })}
          </div>
        </div>

        {/* content grid */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Topics List */}
          <div className="lg:col-span-2 space-y-6">
            <div className="bg-white rounded-3xl border border-slate-100 shadow-sm overflow-hidden">
              <div className="p-6 border-b border-slate-50 flex items-center justify-between">
                <div className="flex items-center gap-3">
                  <div className="p-2 bg-blue-50 text-blue-600 rounded-xl">
                    {React.createElement(SubjectIcons[activeSubject], { size: 18 })}
                  </div>
                  <h2 className="text-lg font-bold text-slate-800">{SubjectLabels[activeSubject]}</h2>
                </div>
                {summary && (
                  <div className="text-right">
                    <p className="text-xs font-bold text-slate-400 uppercase tracking-widest mb-1">Subject Progress</p>
                    <div className="flex items-center gap-3">
                      <span className="text-sm font-black text-blue-600">{Math.round(summary.percentage)}%</span>
                      <div className="w-24 h-1.5 bg-slate-100 rounded-full overflow-hidden">
                        <div 
                          className="h-full bg-blue-600 transition-all duration-500"
                          style={{ width: `${summary.percentage}%` }}
                        />
                      </div>
                    </div>
                  </div>
                )}
              </div>

              <div className="p-2">
                {loading ? (
                  <div className="p-12 text-center text-slate-400">
                    <FaSync className="animate-spin mx-auto mb-2" />
                    <p className="text-sm">Loading topics...</p>
                  </div>
                ) : (
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-2">
                    {topics.map(topic => (
                      <div 
                        key={topic.id}
                        onClick={() => handleToggle(topic.id)}
                        className={`group p-4 rounded-2xl border cursor-pointer transition-all ${
                          topic.completed 
                          ? 'bg-slate-50 border-slate-100' 
                          : 'bg-white border-white hover:border-blue-100 hover:shadow-md'
                        }`}
                      >
                        <div className="flex items-center justify-between mb-3">
                          <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border ${difficultyColor(topic.difficulty)}`}>
                            {topic.difficulty}
                          </span>
                          <div className={`transition-colors ${topic.completed ? 'text-blue-600' : 'text-slate-100 group-hover:text-blue-100'}`}>
                            <FaCheckCircle size={20} />
                          </div>
                        </div>
                        <h3 className={`font-bold text-sm ${topic.completed ? 'text-slate-400 line-through' : 'text-slate-700'}`}>
                          {topic.name}
                        </h3>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          </div>

          {/* AI Strategy Column */}
          <div className="space-y-6">
            <div className="bg-slate-900 rounded-3xl p-8 text-white relative overflow-hidden shadow-2xl shadow-slate-200">
              <div className="relative z-10">
                <div className="inline-flex p-3 bg-white/10 backdrop-blur-md rounded-2xl mb-6">
                  <FaBrain className="text-blue-400 text-2xl" />
                </div>
                <h3 className="text-xl font-bold mb-3 font-outfit">AI Study Optimizer</h3>
                <p className="text-slate-400 text-sm leading-relaxed mb-8">
                  Generate a specialized preparation plan. We prioritize <span className="text-red-400 font-bold">Hard</span> topics first to maximize efficiency while you're fresh.
                </p>
                <button
                  onClick={handleGenerateAI}
                  disabled={isGenerating || loading}
                  className="w-full py-4 bg-blue-600 hover:bg-blue-500 disabled:bg-slate-700 rounded-2xl font-black text-sm uppercase tracking-widest transition-all flex items-center justify-center gap-3 shadow-xl shadow-blue-900/40"
                >
                  {isGenerating ? <FaSync className="animate-spin" /> : <FaBrain />}
                  {isGenerating ? 'Analyzing...' : 'Generate AI Plan'}
                </button>
              </div>
              <div className="absolute top-0 right-0 -mr-12 -mt-12 w-48 h-48 bg-blue-500/10 rounded-full blur-3xl" />
              <div className="absolute bottom-0 left-0 -ml-12 -mb-12 w-48 h-48 bg-indigo-500/10 rounded-full blur-3xl" />
            </div>

            {aiPlan && (
              <div className="bg-white rounded-3xl border border-blue-100 shadow-sm overflow-hidden animate-in slide-in-from-bottom duration-300">
                <div className="bg-blue-600 p-4 text-white flex justify-between items-center">
                  <h4 className="font-bold text-sm">Targeted Schedule</h4>
                  <span className="text-[10px] bg-white/20 px-2 py-1 rounded-full font-bold uppercase">{aiPlan.length} Day Plan</span>
                </div>
                <div className="p-4 space-y-4 max-h-[400px] overflow-y-auto">
                  {aiPlan.map((day: any, idx: number) => (
                    <div key={idx} className="relative pl-6 pb-4 border-l border-blue-50 last:border-0 last:pb-0">
                      <div className="absolute left-0 top-0 -ml-[5px] w-2.5 h-2.5 rounded-full bg-blue-600 ring-4 ring-blue-50" />
                      <div className="mb-2">
                         <h5 className="font-bold text-sm text-slate-800">Day {day.day}</h5>
                      </div>
                      <div className="space-y-1.5">
                        {day.topics.map((topicName: string, tIdx: number) => (
                          <div key={tIdx} className="bg-slate-50 p-2.5 rounded-xl border border-slate-100">
                             <p className="text-xs font-bold text-slate-700">{topicName}</p>
                          </div>
                        ))}
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {!aiPlan && !isGenerating && (
              <div className="p-8 border-2 border-dashed border-slate-200 rounded-3xl text-center">
                <div className="w-12 h-12 bg-slate-50 rounded-full flex items-center justify-center mx-auto mb-4">
                  <FaChevronRight className="text-slate-200" />
                </div>
                <p className="text-xs font-bold text-slate-400 uppercase tracking-widest leading-loose">
                  Select a subject<br/>and generate your plan
                </p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default InterviewPrep;
