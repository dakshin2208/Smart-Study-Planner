import React from 'react';
import { useNavigate } from 'react-router-dom';
import { FaBrain, FaCalendarAlt, FaLaptopCode, FaRocket, FaClock } from 'react-icons/fa';
import { motion } from 'framer-motion';

const Landing: React.FC = () => {
  const navigate = useNavigate();

  const features = [
    {
      id: 'ai',
      title: 'AI Study Planner',
      desc: 'Let Gemini optimize your syllabus based on difficulty and deadlines.',
      icon: FaBrain,
      path: '/ai-planner',
      color: 'blue',
      badge: 'Advanced'
    },
    {
      id: 'manual',
      title: 'Study Tasks',
      desc: 'Take control with our manual task manager. Perfect for daily TO-DOs.',
      icon: FaCalendarAlt,
      path: '/manual-planner',
      color: 'indigo',
      badge: 'Core'
    },
    {
      id: 'interview',
      title: 'Interview Preparation',
      desc: 'Master DSA, DBMS, and Systems with curated topics and tracking.',
      icon: FaLaptopCode,
      path: '/interview-prep',
      color: 'teal',
      badge: 'Expert'
    }
  ];

  return (
    <div className="min-h-screen bg-[#F8FAFC] font-outfit">
      {/* Hero Section */}
      <header className="max-w-7xl mx-auto px-6 py-20 text-center">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6 }}
        >
          <div className="inline-flex items-center gap-2 px-4 py-2 bg-blue-50 text-blue-600 rounded-full text-xs font-bold uppercase tracking-widest mb-8">
            <FaRocket /> The Future of Learning
          </div>
          <h1 className="text-5xl md:text-7xl font-black text-slate-900 mb-6 leading-tight">
            Master Your Study <br /> 
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600">With Intelligence</span>
          </h1>
          <p className="text-slate-500 text-lg md:text-xl max-w-2xl mx-auto mb-12 font-medium">
            Choose your mode of productivity. From AI-optimized schedules to manual task tracking, we provide everything you need to succeed.
          </p>
        </motion.div>

        {/* Action Cards */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8 max-w-6xl mx-auto mt-20">
          {features.map((f, idx) => (
            <motion.div
              key={f.id}
              initial={{ opacity: 0, y: 30 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.2 + idx * 0.1 }}
              whileHover={{ y: -10 }}
              onClick={() => navigate(f.path)}
              className="bg-white p-8 rounded-[40px] shadow-xl shadow-slate-200/50 border border-slate-100 cursor-pointer group text-left relative overflow-hidden"
            >
              <div className={`w-16 h-16 rounded-3xl bg-${f.color}-50 text-${f.color}-600 flex items-center justify-center mb-8 group-hover:bg-${f.color}-600 group-hover:text-white transition-all duration-300`}>
                <f.icon size={28} />
              </div>
              <div className="flex justify-between items-start mb-4">
                <h3 className="text-2xl font-bold text-slate-800">{f.title}</h3>
                <span className={`text-[10px] font-bold px-3 py-1 bg-${f.color}-50 text-${f.color}-600 rounded-full uppercase tracking-widest`}>
                  {f.badge}
                </span>
              </div>
              <p className="text-slate-500 font-medium leading-relaxed">
                {f.desc}
              </p>
              
              <div className="mt-8 flex items-center gap-2 text-slate-400 font-bold text-sm group-hover:text-blue-600 transition-colors">
                Get Started <FaClock className="text-xs" />
              </div>

              {/* Decorative backgrounds */}
              <div className={`absolute top-0 right-0 -mr-12 -mt-12 w-32 h-32 bg-${f.color}-500/5 rounded-full blur-2xl group-hover:bg-${f.color}-500/10 transition-colors`} />
            </motion.div>
          ))}
        </div>
      </header>

      {/* Footer Branding */}
      <footer className="py-12 border-t border-slate-100 mt-20">
        <div className="max-w-7xl mx-auto px-6 flex justify-between items-center opacity-50">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 bg-slate-900 rounded-lg" />
            <span className="font-bold text-slate-900">Smart Study Planner</span>
          </div>
          <p className="text-sm font-medium text-slate-500">Built for high-performance students</p>
        </div>
      </footer>
    </div>
  );
};

export default Landing;
