import React, { useState } from 'react';
import { suggestSubject, addSubject } from '../services/api';
import { FaMagic, FaKeyboard, FaPlus, FaTrash, FaCheck, FaTimes } from 'react-icons/fa';

interface SuggestedChapter {
  name: string;
  estimatedHours: number;
  order: number;
}

interface SubjectWizardProps {
  studyPlanId: number;
  onComplete: () => void;
  onCancel: () => void;
}

const SubjectWizard: React.FC<SubjectWizardProps> = ({ studyPlanId, onComplete, onCancel }) => {
  const [step, setStep] = useState(1);
  const [mode, setMode] = useState<'ai' | 'manual' | null>(null);
  const [subjectName, setSubjectName] = useState('');
  const [chapters, setChapters] = useState<SuggestedChapter[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handlePredictPlan = async () => {
    if (!subjectName) return;
    setLoading(true);
    setError(null);
    try {
      const data = await suggestSubject(subjectName);
      setChapters(data.chapters);
      setStep(3);
    } catch (err) {
      setError("AI was unable to brainstorm this subject. Try manual mode.");
      setMode('manual');
      setStep(2);
    } finally {
      setLoading(false);
    }
  };

  const handleAddChapter = () => {
    setChapters([...chapters, { name: '', estimatedHours: 1, order: chapters.length + 1 }]);
  };

  const handleUpdateChapter = (index: number, field: keyof SuggestedChapter, value: any) => {
    const newChapters = [...chapters];
    newChapters[index] = { ...newChapters[index], [field]: value };
    setChapters(newChapters);
  };

  const handleRemoveChapter = (index: number) => {
    setChapters(chapters.filter((_, i) => i !== index));
  };

  const handleSubmit = async () => {
    if (!subjectName || chapters.length === 0) return;
    setLoading(true);
    try {
      await addSubject({
        studyPlanId,
        name: subjectName,
        chapters: chapters.map((c, i) => ({ ...c, order: i + 1 }))
      });
      onComplete();
    } catch (err) {
      setError("Failed to save subject. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-white rounded-2xl shadow-xl border border-gray-100 overflow-hidden max-w-2xl mx-auto">
      <div className="p-6 border-b border-gray-50 flex justify-between items-center bg-gray-50/50">
        <h2 className="text-xl font-bold text-gray-800">New Subject</h2>
        <button onClick={onCancel} className="text-gray-400 hover:text-gray-600">
          <FaTimes />
        </button>
      </div>

      <div className="p-8">
        {step === 1 && (
          <div className="space-y-6">
            <p className="text-gray-500 text-center">How would you like to add your subject?</p>
            <div className="grid grid-cols-2 gap-4">
              <button
                onClick={() => { setMode('ai'); setStep(2); }}
                className="flex flex-col items-center gap-4 p-6 rounded-2xl border-2 border-dashed border-gray-200 hover:border-blue-500 hover:bg-blue-50 transition-all group"
              >
                <div className="p-4 bg-blue-100 rounded-full text-blue-600 group-hover:scale-110 transition-transform">
                  <FaMagic size={24} />
                </div>
                <div className="text-center">
                  <span className="block font-bold text-gray-800 text-sm">AI Smart Add</span>
                  <span className="text-xs text-gray-400">Gen-AI chapter prediction</span>
                </div>
              </button>
              <button
                onClick={() => { setMode('manual'); setStep(2); }}
                className="flex flex-col items-center gap-4 p-6 rounded-2xl border-2 border-dashed border-gray-200 hover:border-indigo-500 hover:bg-indigo-50 transition-all group"
              >
                <div className="p-4 bg-indigo-100 rounded-full text-indigo-600 group-hover:scale-110 transition-transform">
                  <FaKeyboard size={24} />
                </div>
                <div className="text-center">
                  <span className="block font-bold text-gray-800 text-sm">Manual Entry</span>
                  <span className="text-xs text-gray-400">Complete control</span>
                </div>
              </button>
            </div>
          </div>
        )}

        {step === 2 && (
          <div className="space-y-6 animate-in fade-in slide-in-from-bottom-2 duration-300">
            <div>
              <label className="block text-xs font-bold text-gray-500 uppercase tracking-wider mb-2">Subject Name</label>
              <input
                type="text"
                placeholder="e.g. Quantum Physics, Modern History"
                className="w-full px-4 py-3 rounded-xl border border-gray-200 focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all"
                value={subjectName}
                onChange={(e) => setSubjectName(e.target.value)}
              />
            </div>
            <button
              onClick={mode === 'ai' ? handlePredictPlan : () => setStep(3)}
              disabled={!subjectName || loading}
              className="w-full py-4 rounded-xl bg-gray-900 text-white font-bold hover:bg-black transition-all disabled:bg-gray-200 flex items-center justify-center gap-2"
            >
              {loading ? (
                <div className="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin" />
              ) : (
                mode === 'ai' ? <><FaMagic /> Suggest Plan</> : 'Next'
              )}
            </button>
          </div>
        )}

        {step === 3 && (
          <div className="space-y-6 animate-in fade-in slide-in-from-bottom-2 duration-300">
            <div className="flex justify-between items-center">
              <h3 className="font-bold text-gray-800">
                {mode === 'ai' ? 'AI Brainstormed Content' : 'Add Chapters'}
              </h3>
              <button onClick={handleAddChapter} className="text-blue-600 text-xs font-bold flex items-center gap-1 hover:underline">
                <FaPlus /> Add Item
              </button>
            </div>

            <div className="max-h-64 overflow-y-auto space-y-3 pr-2 custom-scrollbar">
              {chapters.map((chapter, idx) => (
                <div key={idx} className="flex gap-2 items-center">
                  <div className="flex-1">
                    <input
                      type="text"
                      className="w-full px-3 py-2 text-sm rounded-lg border border-gray-100 focus:border-blue-300 outline-none"
                      placeholder="Topic Name"
                      value={chapter.name}
                      onChange={(e) => handleUpdateChapter(idx, 'name', e.target.value)}
                    />
                  </div>
                  <div className="w-20">
                    <input
                      type="number"
                      className="w-full px-3 py-2 text-sm rounded-lg border border-gray-100 focus:border-blue-300 outline-none"
                      value={chapter.estimatedHours}
                      onChange={(e) => handleUpdateChapter(idx, 'estimatedHours', parseFloat(e.target.value))}
                    />
                  </div>
                  <button onClick={() => handleRemoveChapter(idx)} className="text-red-300 hover:text-red-500 transition-colors p-2">
                    <FaTrash size={12} />
                  </button>
                </div>
              ))}
            </div>

            <div className="pt-6 flex gap-3">
              <button 
                onClick={() => setStep(2)} 
                className="flex-1 py-3 rounded-xl border border-gray-200 font-bold text-gray-600 hover:bg-gray-50 transition-all text-sm"
              >
                Back
              </button>
              <button 
                onClick={handleSubmit} 
                disabled={loading || chapters.length === 0}
                className="flex-[2] py-3 rounded-xl bg-blue-600 text-white font-bold hover:bg-blue-700 transition-all flex items-center justify-center gap-2 text-sm shadow-md shadow-blue-100"
              >
                {loading ? (
                  <div className="w-5 h-5 border-2 border-white/20 border-t-white rounded-full animate-spin" />
                ) : (
                  <><FaCheck /> Save Plan & Start Tracking</>
                )}
              </button>
            </div>
          </div>
        )}

        {error && <p className="mt-4 text-xs text-red-500 text-center font-medium bg-red-50 py-2 rounded-lg">{error}</p>}
      </div>
    </div>
  );
};

export default SubjectWizard;
