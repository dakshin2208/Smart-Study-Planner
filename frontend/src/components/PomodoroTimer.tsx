import React, { useState, useEffect } from 'react';
import { FaPlay, FaPause, FaSync, FaClock, FaCoffee } from 'react-icons/fa';

const PomodoroTimer: React.FC = () => {
    const [timeLeft, setTimeLeft] = useState(25 * 60);
    const [isActive, setIsActive] = useState(false);
    const [mode, setMode] = useState<'work' | 'break'>('work');

    useEffect(() => {
        let interval: any = null;
        if (isActive && timeLeft > 0) {
            interval = setInterval(() => {
                setTimeLeft(prev => prev - 1);
            }, 1000);
        } else if (timeLeft === 0) {
            const nextMode = mode === 'work' ? 'break' : 'work';
            setMode(nextMode);
            setTimeLeft(nextMode === 'work' ? 25 * 60 : 5 * 60);
            setIsActive(false);
            // Optional: Notification or sound
        }
        return () => clearInterval(interval);
    }, [isActive, timeLeft, mode]);

    const toggle = () => setIsActive(!isActive);
    const reset = () => {
        setIsActive(false);
        setTimeLeft(mode === 'work' ? 25 * 60 : 5 * 60);
    };

    const formatTime = (seconds: number) => {
        const m = Math.floor(seconds / 60);
        const s = seconds % 60;
        return `${m}:${s < 10 ? '0' : ''}${s}`;
    };

    return (
        <div className="bg-slate-900 rounded-[32px] p-6 text-white shadow-xl shadow-slate-200 overflow-hidden relative">
            <div className="relative z-10 flex flex-col items-center">
                <div className="flex gap-4 mb-6">
                    <button 
                      onClick={() => { setMode('work'); setTimeLeft(25 * 60); setIsActive(false); }}
                      className={`px-4 py-1.5 rounded-full text-[10px] font-bold uppercase tracking-widest transition-all ${mode === 'work' ? 'bg-blue-600' : 'bg-white/10 text-slate-400'}`}
                    >
                        Focus
                    </button>
                    <button 
                      onClick={() => { setMode('break'); setTimeLeft(5 * 60); setIsActive(false); }}
                      className={`px-4 py-1.5 rounded-full text-[10px] font-bold uppercase tracking-widest transition-all ${mode === 'break' ? 'bg-teal-600' : 'bg-white/10 text-slate-400'}`}
                    >
                        Break
                    </button>
                </div>

                <div className="text-6xl font-black mb-8 font-mono tracking-tighter">
                    {formatTime(timeLeft)}
                </div>

                <div className="flex gap-3">
                    <button 
                      onClick={toggle}
                      className={`w-14 h-14 rounded-2xl flex items-center justify-center text-xl transition-all shadow-lg ${isActive ? 'bg-slate-700' : 'bg-blue-600 hover:bg-blue-500 shadow-blue-900/40'}`}
                    >
                        {isActive ? <FaPause /> : <FaPlay className="ml-1" />}
                    </button>
                    <button 
                      onClick={reset}
                      className="w-14 h-14 rounded-2xl bg-white/10 hover:bg-white/20 flex items-center justify-center text-xl transition-all"
                    >
                        <FaSync />
                    </button>
                </div>

                <p className="mt-6 text-[10px] font-bold text-slate-500 uppercase tracking-widest flex items-center gap-2">
                    {mode === 'work' ? <FaClock /> : <FaCoffee />}
                    {mode === 'work' ? "Stay Focused" : "Rest Time"}
                </p>
            </div>
            {/* Background elements */}
            <div className="absolute top-0 right-0 -mr-10 -mt-10 w-40 h-40 bg-blue-500/10 rounded-full blur-3xl" />
        </div>
    );
};

export default PomodoroTimer;
