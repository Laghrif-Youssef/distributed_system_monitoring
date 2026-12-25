import { UserSession } from '../types';

export type Page = 'dashboard' | 'alerts' | 'interventions' | 'thresholds' | 'serre';

interface Props {
  session: UserSession;
  currentPage: Page;
  activeAlertsCount: number;
  onNavigate: (page: Page) => void;
  onLogout: () => void;
}

export function Navbar({ session, currentPage, activeAlertsCount, onNavigate, onLogout }: Props) {
  return (
    <nav className="navbar">
      <div className="nav-links">
        <strong>Serres IoT</strong>
        <button className={currentPage === 'dashboard' ? 'active' : ''} onClick={() => onNavigate('dashboard')}>
          Tableau de bord
        </button>
        <button className={currentPage === 'alerts' ? 'active' : ''} onClick={() => onNavigate('alerts')}>
          Alertes ({activeAlertsCount})
        </button>
        <button className={currentPage === 'interventions' ? 'active' : ''} onClick={() => onNavigate('interventions')}>
          Interventions
        </button>
        <button className={currentPage === 'thresholds' ? 'active' : ''} onClick={() => onNavigate('thresholds')}>
          Seuils
        </button>
      </div>
      <div className="nav-user">
        <span>{session.username} ({session.role})</span>
        <button onClick={onLogout}>Déconnexion</button>
      </div>
    </nav>
  );
}
