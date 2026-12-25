import { useEffect, useState } from 'react';
import { StatusBadge } from '../components/StatusBadge';
import { downloadCsv, fetchAlerts, resolveAlert } from '../services/api';
import { Alert, UserSession } from '../types';

interface Props {
  session: UserSession;
  refreshTick: number;
  onChanged: () => void;
}

export function AlertsPage({ session, refreshTick, onChanged }: Props) {
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [activeOnly, setActiveOnly] = useState(false);

  useEffect(() => {
    fetchAlerts(session.authHeader, activeOnly).then(setAlerts).catch(() => {});
  }, [session.authHeader, activeOnly, refreshTick]);

  const handleResolve = async (id: string) => {
    await resolveAlert(session.authHeader, id);
    onChanged();
  };

  return (
    <div>
      <div className="section-header">
        <h2>Alertes et historique</h2>
        <div>
          <label className="inline-check">
            <input type="checkbox" checked={activeOnly} onChange={(e) => setActiveOnly(e.target.checked)} />
            Actives uniquement
          </label>
          <button onClick={() => downloadCsv(session.authHeader, '/api/export/alerts', 'alerts.csv')}>
            Export CSV Alertes
          </button>
        </div>
      </div>

      <table>
        <thead>
          <tr>
            <th>Serre</th>
            <th>Type</th>
            <th>Capteur</th>
            <th>Statut</th>
            <th>Message</th>
            <th>Date</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {alerts.map((a) => (
            <tr key={a.id}>
              <td>{a.serreId}</td>
              <td>{a.type}</td>
              <td>{a.capteur || '-'}</td>
              <td><StatusBadge status={a.statut} /></td>
              <td>{a.message}</td>
              <td>{a.dateCreation.replace('T', ' ').slice(0, 19)}</td>
              <td>
                {a.statut === 'ACTIVE' && (
                  <button onClick={() => handleResolve(a.id)}>Résoudre</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
