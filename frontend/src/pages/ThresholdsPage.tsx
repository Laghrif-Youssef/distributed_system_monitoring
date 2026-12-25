import { FormEvent, useEffect, useState } from 'react';
import { fetchThresholds, updateThresholds } from '../services/api';
import { ThresholdConfig, UserSession } from '../types';

interface Props {
  session: UserSession;
}

export function ThresholdsPage({ session }: Props) {
  const [config, setConfig] = useState<ThresholdConfig | null>(null);
  const [message, setMessage] = useState('');
  const isAdmin = session.role === 'ADMINISTRATEUR';

  useEffect(() => {
    fetchThresholds(session.authHeader).then(setConfig).catch(() => {});
  }, [session.authHeader]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!config) return;
    setMessage('');
    try {
      const updated = await updateThresholds(session.authHeader, config);
      setConfig(updated);
      setMessage('Seuils mis à jour.');
    } catch (err) {
      setMessage((err as Error).message);
    }
  };

  if (!config) return <p>Chargement...</p>;

  return (
    <div>
      <h2>Configuration des seuils d'alerte</h2>
      <form className="card thresholds-form" onSubmit={handleSubmit}>
        <label>Température Min (°C)
          <input type="number" step="0.5" disabled={!isAdmin} value={config.tempMin}
            onChange={(e) => setConfig({ ...config, tempMin: Number(e.target.value) })} />
        </label>
        <label>Température Max (°C)
          <input type="number" step="0.5" disabled={!isAdmin} value={config.tempMax}
            onChange={(e) => setConfig({ ...config, tempMax: Number(e.target.value) })} />
        </label>
        <label>Humidité Air Min (%)
          <input type="number" step="1" disabled={!isAdmin} value={config.humiditeAirMin}
            onChange={(e) => setConfig({ ...config, humiditeAirMin: Number(e.target.value) })} />
        </label>
        <label>Humidité Air Max (%)
          <input type="number" step="1" disabled={!isAdmin} value={config.humiditeAirMax}
            onChange={(e) => setConfig({ ...config, humiditeAirMax: Number(e.target.value) })} />
        </label>
        <label>Humidité Sol Min (%)
          <input type="number" step="1" disabled={!isAdmin} value={config.humiditeSolMin}
            onChange={(e) => setConfig({ ...config, humiditeSolMin: Number(e.target.value) })} />
        </label>
        <label>Humidité Sol Max (%)
          <input type="number" step="1" disabled={!isAdmin} value={config.humiditeSolMax}
            onChange={(e) => setConfig({ ...config, humiditeSolMax: Number(e.target.value) })} />
        </label>
        {isAdmin ? (
          <button type="submit">Enregistrer</button>
        ) : (
          <p className="hint">Seul un ADMINISTRATEUR peut modifier les seuils.</p>
        )}
        {message && <p>{message}</p>}
      </form>
    </div>
  );
}
