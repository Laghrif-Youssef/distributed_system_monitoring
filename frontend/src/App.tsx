import { useEffect, useState } from 'react';
import { AlertBanner } from './components/AlertBanner';
import { Navbar, Page } from './components/Navbar';
import { useAuth } from './hooks/useAuth';
import { useWebSocket } from './hooks/useWebSocket';
import { AlertsPage } from './pages/AlertsPage';
import { DashboardPage } from './pages/DashboardPage';
import { InterventionsPage } from './pages/InterventionsPage';
import { LoginPage } from './pages/LoginPage';
import { SerreDetailPage } from './pages/SerreDetailPage';
import { ThresholdsPage } from './pages/ThresholdsPage';
import { fetchAlerts } from './services/api';

export function App() {
  const { session, signIn, signOut } = useAuth();
  const [page, setPage] = useState<Page>('dashboard');
  const [selectedSerreId, setSelectedSerreId] = useState<string>('');
  const [refreshTick, setRefreshTick] = useState(0);
  const [activeAlertsCount, setActiveAlertsCount] = useState(0);

  const triggerRefresh = () => setRefreshTick((t) => t + 1);
  const { notifications, clearNotifications } = useWebSocket(Boolean(session), triggerRefresh);

  // Actualisation périodique toutes les 3 secondes
  useEffect(() => {
    if (!session) return;
    const id = setInterval(triggerRefresh, 3000);
    return () => clearInterval(id);
  }, [session]);

  useEffect(() => {
    if (!session) return;
    fetchAlerts(session.authHeader, true).then((list) => setActiveAlertsCount(list.length)).catch(() => {});
  }, [session, refreshTick]);

  if (!session) {
    return <LoginPage onLogin={signIn} />;
  }

  return (
    <div className="container">
      <Navbar
        session={session}
        currentPage={page}
        activeAlertsCount={activeAlertsCount}
        onNavigate={setPage}
        onLogout={signOut}
      />
      <AlertBanner notifications={notifications} onClear={clearNotifications} />

      <main>
        {page === 'dashboard' && (
          <DashboardPage
            session={session}
            refreshTick={refreshTick}
            onSelectSerre={(id) => {
              setSelectedSerreId(id);
              setPage('serre');
            }}
          />
        )}
        {page === 'serre' && (
          <SerreDetailPage
            session={session}
            serreId={selectedSerreId}
            refreshTick={refreshTick}
            onBack={() => setPage('dashboard')}
          />
        )}
        {page === 'alerts' && (
          <AlertsPage session={session} refreshTick={refreshTick} onChanged={triggerRefresh} />
        )}
        {page === 'interventions' && (
          <InterventionsPage session={session} refreshTick={refreshTick} onChanged={triggerRefresh} />
        )}
        {page === 'thresholds' && <ThresholdsPage session={session} />}
      </main>
    </div>
  );
}
export default App;
