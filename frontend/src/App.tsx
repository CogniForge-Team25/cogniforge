import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import type { ReactElement } from 'react';
import { AuthProvider } from './auth/AuthContext';
import RequireAuth from './auth/RequireAuth';
import { EVIDENCE_WRITERS } from './auth/roles';
import Layout from './components/Layout';
import { NAV_ITEMS } from './components/navigation';
import ActivatePage from './pages/ActivatePage';
import ComingSoonPage from './pages/ComingSoonPage';
import DashboardPage from './pages/DashboardPage';
import EvidenceDetailPage from './pages/evidence/EvidenceDetailPage';
import EvidenceFormPage from './pages/evidence/EvidenceFormPage';
import EvidencePage from './pages/evidence/EvidencePage';
import FrameworksPage from './pages/FrameworksPage';
import LoginPage from './pages/LoginPage';

// Built screens. Every other sidebar item shows ComingSoonPage until it is built.
const PAGES: Record<string, ReactElement> = {
  '/dashboard': <DashboardPage />,
  '/evidence': <EvidencePage />,
};

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/activate" element={<ActivatePage />} />
          <Route element={<RequireAuth />}>
            <Route element={<Layout />}>
              {NAV_ITEMS.map((item) => (
                <Route key={item.path} element={<RequireAuth allowedRoles={item.allowedRoles} />}>
                  <Route
                    path={item.path}
                    element={PAGES[item.path] ?? <ComingSoonPage title={item.label} />}
                  />
                </Route>
              ))}
              <Route path="/frameworks" element={<FrameworksPage />} />
              <Route path="/evidence/:id" element={<EvidenceDetailPage />} />
              <Route element={<RequireAuth allowedRoles={EVIDENCE_WRITERS} />}>
                <Route path="/evidence/new" element={<EvidenceFormPage />} />
              </Route>
            </Route>
          </Route>
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}