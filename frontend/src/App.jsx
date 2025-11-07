import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import PlanCreationPage from './pages/PlanCreationPage';
import DashboardPage from './pages/DashboardPage';
import ProgressPage from './pages/ProgressPage';
import StatisticsPage from './pages/StatisticsPage';
import RevisionsPage from './pages/RevisionsPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import Navigation from './components/Navigation';
import ProtectedRoute from './components/ProtectedRoute';
import { authService } from './services/authService';

function App() {
  const isAuthenticated = authService.isAuthenticated();

  return (
    <Router>
      <div className="min-h-screen bg-gray-50 flex flex-col">
        {isAuthenticated && <Navigation />}
        <main className="flex-1">
          <Routes>
          <Route path="/login" element={isAuthenticated ? <Navigate to="/create-plan" replace /> : <LoginPage />} />
          <Route path="/register" element={isAuthenticated ? <Navigate to="/create-plan" replace /> : <RegisterPage />} />
          <Route path="/" element={<Navigate to={isAuthenticated ? "/create-plan" : "/login"} replace />} />
          <Route 
            path="/create-plan" 
            element={
              <ProtectedRoute>
                <PlanCreationPage />
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/dashboard/:planId" 
            element={
              <ProtectedRoute>
                <DashboardPage />
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/progress/:planId" 
            element={
              <ProtectedRoute>
                <ProgressPage />
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/statistics/:planId" 
            element={
              <ProtectedRoute>
                <StatisticsPage />
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/revisions/:planId" 
            element={
              <ProtectedRoute>
                <RevisionsPage />
              </ProtectedRoute>
            } 
          />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;

