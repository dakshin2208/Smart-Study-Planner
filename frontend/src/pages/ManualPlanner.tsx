import React, { useState, useEffect } from 'react';
import { getManualTasks, createManualTask, toggleManualTask, deleteManualTask } from '../services/api';
import { FaCalendarAlt, FaPlus, FaCheckCircle, FaTrash, FaClipboardList, FaArrowLeft } from 'react-icons/fa';
import { Link } from 'react-router-dom';
import PomodoroTimer from '../components/PomodoroTimer';

const ManualPlanner: React.FC = () => {
    const userId = 1;
    const [tasks, setTasks] = useState<any[]>([]);
    const [loading, setLoading] = useState(false);
    const [newTask, setNewTask] = useState({ subject: '', topic: '', date: new Date().toISOString().split('T')[0] });

    const fetchTasks = async () => {
        setLoading(true);
        try {
            const data = await getManualTasks(userId);
            setTasks(data);
        } catch (err) {
            console.error("Failed to fetch tasks:", err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchTasks();
    }, []);

    const handleCreate = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!newTask.subject || !newTask.topic) return;
        try {
            await createManualTask({ ...newTask, userId });
            setNewTask({ subject: '', topic: '', date: new Date().toISOString().split('T')[0] });
            fetchTasks();
        } catch (err) {
            console.error("Failed to create task:", err);
        }
    };

    const handleToggle = async (id: number) => {
        try {
            await toggleManualTask(id);
            fetchTasks();
        } catch (err) {
            console.error("Failed to toggle task:", err);
        }
    };

    const handleDelete = async (id: number) => {
        try {
            await deleteManualTask(id);
            fetchTasks();
        } catch (err) {
            console.error("Failed to delete task:", err);
        }
    };

    // Group tasks by date
    const groupedTasks = tasks.reduce((groups: any, task) => {
        const date = task.date;
        if (!groups[date]) groups[date] = [];
        groups[date].push(task);
        return groups;
    }, {});

    const sortedDates = Object.keys(groupedTasks).sort();

    const stats = {
        total: tasks.length,
        completed: tasks.filter(t => t.completed).length,
        remaining: tasks.filter(t => !t.completed).length
    };

    const percentage = stats.total > 0 ? (stats.completed / stats.total) * 100 : 0;

    return (
        <div className="min-h-screen bg-[#F8FAFC] pb-20 font-outfit">
            <nav className="bg-white shadow-sm p-4 mb-8">
                <div className="max-w-7xl mx-auto flex justify-between items-center">
                    <Link to="/" className="flex items-center gap-2 text-slate-500 hover:text-blue-600 transition-colors font-bold text-sm">
                        <FaArrowLeft /> Back to Home
                    </Link>
                    <h1 className="text-xl font-bold text-slate-800">Manual Study Planner</h1>
                    <div className="w-20" /> {/* Spacer */}
                </div>
            </nav>

            <div className="max-w-7xl mx-auto px-4">
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-10">
                    <div className="lg:col-span-2">
                        {/* Stats Header */}
                        <div className="bg-white rounded-[32px] p-8 shadow-sm border border-slate-100 mb-10 flex flex-col md:flex-row justify-between items-center gap-8">
                            <div>
                                <h2 className="text-3xl font-black text-slate-900 mb-2">Master Your Tasks</h2>
                                <p className="text-slate-500 font-medium">Add, manage, and track your custom study schedule.</p>
                            </div>
                            <div className="flex items-center gap-6">
                                <div className="text-center">
                                    <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-1">Completion</p>
                                    <p className="text-2xl font-black text-blue-600">{Math.round(percentage)}%</p>
                                </div>
                                <div className="w-16 h-16 rounded-full border-4 border-slate-50 relative flex items-center justify-center">
                                    <svg className="w-full h-full transform -rotate-90">
                                        <circle
                                            cx="32" cy="32" r="28"
                                            stroke="currentColor" strokeWidth="4" fill="transparent"
                                            className="text-blue-600"
                                            strokeDasharray={175}
                                            strokeDashoffset={175 - (175 * percentage) / 100}
                                        />
                                    </svg>
                                    <FaClipboardList className="absolute text-blue-600" />
                                </div>
                            </div>
                        </div>

                        {/* Task Form */}
                        <form onSubmit={handleCreate} className="bg-white rounded-[32px] p-6 shadow-sm border border-slate-100 mb-10">
                            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                                <input
                                    type="text"
                                    placeholder="Subject (e.g. Physics)"
                                    value={newTask.subject}
                                    onChange={e => setNewTask({ ...newTask, subject: e.target.value })}
                                    className="bg-slate-50 border-none rounded-2xl px-5 py-4 text-sm font-medium focus:ring-2 focus:ring-blue-500 transition-all outline-none"
                                />
                                <input
                                    type="text"
                                    placeholder="Topic (e.g. Thermodynamics)"
                                    value={newTask.topic}
                                    onChange={e => setNewTask({ ...newTask, topic: e.target.value })}
                                    className="bg-slate-50 border-none rounded-2xl px-5 py-4 text-sm font-medium focus:ring-2 focus:ring-blue-500 transition-all outline-none"
                                />
                                <div className="flex gap-2">
                                    <input
                                        type="date"
                                        value={newTask.date}
                                        onChange={e => setNewTask({ ...newTask, date: e.target.value })}
                                        className="bg-slate-50 border-none rounded-2xl px-5 py-4 text-sm font-medium focus:ring-2 focus:ring-blue-500 transition-all outline-none flex-grow"
                                    />
                                    <button
                                        type="submit"
                                        className="bg-blue-600 text-white p-4 rounded-2xl hover:bg-blue-500 transition-all shadow-lg shadow-blue-200"
                                    >
                                        <FaPlus />
                                    </button>
                                </div>
                            </div>
                        </form>

                        {/* Task List */}
                        <div className="space-y-8">
                            {loading && <p className="text-center text-slate-400 font-medium">Loading tasks...</p>}
                            {!loading && sortedDates.length === 0 && (
                                <div className="text-center py-20 bg-white rounded-[40px] border-2 border-dashed border-slate-200">
                                    <FaClipboardList className="mx-auto text-4xl text-slate-200 mb-4" />
                                    <p className="text-slate-400 font-bold uppercase tracking-widest text-xs">No tasks found. Start by adding one above!</p>
                                </div>
                            )}
                            
                            {sortedDates.map(date => (
                                <div key={date}>
                                    <h3 className="flex items-center gap-2 text-slate-900 font-black text-sm uppercase tracking-widest mb-4">
                                        <FaCalendarAlt className="text-blue-600" />
                                        {date === new Date().toISOString().split('T')[0] ? 'Today' : date}
                                    </h3>
                                    <div className="grid gap-3">
                                        {groupedTasks[date].map((task: any) => (
                                            <div 
                                                key={task.id}
                                                className="bg-white p-5 rounded-[24px] border border-slate-100 shadow-sm flex items-center justify-between group hover:border-blue-100 transition-all"
                                            >
                                                <div className="flex items-center gap-4">
                                                    <button 
                                                        onClick={() => handleToggle(task.id)}
                                                        className={`text-2xl transition-colors ${task.completed ? 'text-blue-600' : 'text-slate-100 hover:text-blue-200'}`}
                                                    >
                                                        <FaCheckCircle />
                                                    </button>
                                                    <div>
                                                        <p className={`font-black text-sm uppercase tracking-wider ${task.completed ? 'text-slate-300' : 'text-blue-600'}`}>
                                                            {task.subject}
                                                        </p>
                                                        <h4 className={`font-bold text-lg ${task.completed ? 'text-slate-400 line-through' : 'text-slate-800'}`}>
                                                            {task.topic}
                                                        </h4>
                                                    </div>
                                                </div>
                                                <button 
                                                    onClick={() => handleDelete(task.id)}
                                                    className="p-3 text-slate-300 hover:text-red-500 hover:bg-red-50 rounded-xl transition-all opacity-0 group-hover:opacity-100"
                                                >
                                                    <FaTrash />
                                                </button>
                                            </div>
                                        ))}
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>

                    {/* Sidebar with Timer */}
                    <div className="space-y-8">
                        <PomodoroTimer />
                        <div className="bg-white rounded-[40px] p-8 shadow-sm border border-slate-100 italic text-slate-400 text-sm leading-relaxed">
                            "The best way to get something done is to begin." — Stay focused with the Pomodoro technique.
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ManualPlanner;
