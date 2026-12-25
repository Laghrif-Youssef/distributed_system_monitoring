import { useEffect, useState } from 'react';
import { StatusBadge } from '../components/StatusBadge';
import { downloadCsv, fetchMesures, fetchSerre } from '../services/api';
import { Mesure, Serre, UserSession } from '../types';

interface Props {
  session: UserSession;
  serreId: string;
  refreshTick: number;
  onBack: () => void;
}

export function SerreDetailPage({ session, serreId, refreshTick, onBack }: Props) {
  const [serre, setSerre] = useState<Serre | null>(null);
  const [mesures, setMesures] = useState<Mesure[]>([]);

  useEffect(() => {
    fetchSerre(session.authHeader, serreId).then(setSerre).catch(() => {});
    fetchMesures(session.authHeader, serreId).then((list) => setMesures([...list].reverse().slice(0, 30))).catch(() => {});
  }, [session.authHeader, serreId, refreshTick]);

  return (
    <div>
      <button onClick={onBack}>&larr; Retour au tableau de bord</button>
      <h2>Détail de la serre : {serreId}</h2>

      {serre && (
        <div className="card">
          <p><strong>Nom :</strong> {serre.nom} | <strong>Site :</strong> {serre.site} | <strong>Surface :</strong> {serre.surface} m²</p>
          <p><strong>État :</strong> <StatusBadge status={serre.statut} /></p>
          {serre.derniereMesure && (
            <p>
              <strong>Dernières mesures :</strong> Température {serre.derniereMesure.temperature} °C |
              Humidité air {serre.derniereMesure.humiditeAir} % |
              Humidité sol {serre.derniereMesure.humiditeSol} %
            </p>
          )}
        </div>
      )}

      <div className="section-header">
        <h3>Historique des mesures (30 dernières)</h3>
        <button onClick={() => downloadCsv(session.authHeader, `/api/export/mesures?serreId=${encodeURIComponent(serreId)}`, `mesures_${serreId}.csv`)}>
          Export CSV
        </button>
      </div>

      <table>
        <thead>
          <tr>
            <th>Horodatage</th>
            <th>Température (°C)</th>
            <th>Humidité Air (%)</th>
            <th>Humidité Sol (%)</th>
          </tr>
        </thead>
        <tbody>
          {mesures.map((m, idx) => (
            <tr key={idx}>
              <td>{m.timestamp.replace('T', ' ').slice(0, 19)}</td>
              <td>{m.temperature}</td>
              <td>{m.humiditeAir}</td>
              <td>{m.humiditeSol}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
