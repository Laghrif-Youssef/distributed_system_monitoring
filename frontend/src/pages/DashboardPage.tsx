import { useEffect, useState } from 'react';
import { StatusBadge } from '../components/StatusBadge';
import { downloadCsv, fetchSerres, fetchStats } from '../services/api';
import { Serre, StatsDto, UserSession } from '../types';

interface Props {
  session: UserSession;
  refreshTick: number;
  onSelectSerre: (id: string) => void;
}

export function DashboardPage({ session, refreshTick, onSelectSerre }: Props) {
  const [serres, setSerres] = useState<Serre[]>([]);
  const [stats, setStats] = useState<StatsDto | null>(null);
  const [filterId, setFilterId] = useState('');
  const [filterSite, setFilterSite] = useState('');
  const [filterStatut, setFilterStatut] = useState('');

  useEffect(() => {
    fetchSerres(session.authHeader, filterId, filterSite, filterStatut).then(setSerres).catch(() => {});
    fetchStats(session.authHeader).then(setStats).catch(() => {});
  }, [session.authHeader, filterId, filterSite, filterStatut, refreshTick]);

  return (
    <div>
      <h2>Tableau de bord</h2>

      {stats && (
        <div className="stats-grid">
          <div className="stat-card">Serres : <strong>{stats.totalSerres}</strong></div>
          <div className="stat-card">Normales : <strong>{stats.serresNormales}</strong></div>
          <div className="stat-card">En alerte : <strong>{stats.serresEnAlerte}</strong></div>
          <div className="stat-card">Inactives : <strong>{stats.serresInactives}</strong></div>
          <div className="stat-card">Alertes actives : <strong>{stats.alertesActives}</strong></div>
          <div className="stat-card">Interventions actives : <strong>{stats.interventionsEnCours}</strong></div>
        </div>
      )}

      <div className="filters">
        <input
          placeholder="Filtrer par identifiant..."
          value={filterId}
          onChange={(e) => setFilterId(e.target.value)}
        />
        <input
          placeholder="Filtrer par site..."
          value={filterSite}
          onChange={(e) => setFilterSite(e.target.value)}
        />
        <select value={filterStatut} onChange={(e) => setFilterStatut(e.target.value)}>
          <option value="">Tous les états</option>
          <option value="NORMALE">NORMALE</option>
          <option value="ALERTE">ALERTE</option>
          <option value="INACTIVE">INACTIVE</option>
          <option value="PANNE_CAPTEUR">PANNE_CAPTEUR</option>
        </select>
        <button onClick={() => downloadCsv(session.authHeader, '/api/export/mesures', 'mesures.csv')}>
          Export CSV Mesures
        </button>
      </div>

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Nom</th>
            <th>Site</th>
            <th>État</th>
            <th>Temp. (°C)</th>
            <th>Hum. Air (%)</th>
            <th>Hum. Sol (%)</th>
            <th>Dernier message</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {serres.map((s) => (
            <tr key={s.id}>
              <td>{s.id}</td>
              <td>{s.nom}</td>
              <td>{s.site}</td>
              <td><StatusBadge status={s.statut} /></td>
              <td>{s.derniereMesure && !Number.isNaN(s.derniereMesure.temperature) ? s.derniereMesure.temperature : 'N/A'}</td>
              <td>{s.derniereMesure && !Number.isNaN(s.derniereMesure.humiditeAir) ? s.derniereMesure.humiditeAir : 'N/A'}</td>
              <td>{s.derniereMesure && !Number.isNaN(s.derniereMesure.humiditeSol) ? s.derniereMesure.humiditeSol : 'N/A'}</td>
              <td>{s.dernierMessage ? s.dernierMessage.replace('T', ' ').slice(0, 19) : '-'}</td>
              <td><button onClick={() => onSelectSerre(s.id)}>Détail</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
