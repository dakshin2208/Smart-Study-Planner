import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Landing from './pages/Landing';
import Dashboard from './pages/Dashboard';
import InterviewPrep from './pages/InterviewPrep';
import ManualPlanner from './pages/ManualPlanner';

function App() {
  return (
    <Router>
      <div className="App font-outfit text-slate-900">
        <Routes>
          <Route path="/" element={<Landing />} />
          <Route path="/ai-planner" element={<Dashboard />} />
          <Route path="/manual-planner" element={<ManualPlanner />} />
          <Route path="/interview-prep" element={<InterviewPrep />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;
