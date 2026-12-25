import { FormEvent, useEffect, useState } from 'react';
import { StatusBadge } from '../components/StatusBadge';
import {
  assignIntervention,
  closeIntervention,
  createIntervention,
  downloadCsv,
  fetchEquipes,
  fetchInterventions,
  fetchRessources,
  fetchSerres,
  startIntervention
} from '../services/api';
import { Equipe, Intervention, Ressource, Serre, UserSession } from '../types';

interface Props {
  session: UserSession;
  refreshTick: number;
  onChanged: () => void;
}

export function InterventionsPage({ session, refreshTick, onChanged }: Props) {
  const [interventions, setInterventions] = useState<Intervention[]>([]);
  const [equipes, setEquipes] = useState<Equipe[]>([]);
  const [ressources, setRessources] = useState<Ressource[]>([]);
  const [serres, setSerres] = useState<Serre[]>([]);

  const [serreId, setSerreId] = useState('SERRE_01');
  const [titre, setTitre] = useState('');
  const [description, setDescription] = useState('');
  const [selectedEquipe, setSelectedEquipe] = useState<Record<string, string>>({});
  const [selectedRessource, setSelectedRessource] = useState<Record<string, string>>({});
  const [error, setError] = useState('');

  useEffect(() => {
    fetchInterventions(session.authHeader).then(setInterventions).catch(() => {});
    fetchEquipes(session.authHeader).then(setEquipes).catch(() => {});
    fetchRessources(session.authHeader).then(setRessources).catch(() => {});
    fetchSerres(session.authHeader).then((list) => {
      setSerres(list);
      if (list.length > 0 && !list.some((s) => s.id === serreId)) {
        setSerreId(list[0].id);
      }
    }).catch(() => {});
  }, [session.authHeader, refreshTick]);

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      await createIntervention(session.authHeader, serreId, titre, description);
      setTitre('');
      setDescription('');
      onChanged();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const runAction = async (fn: () => Promise<unknown>) => {
    setError('');
    try {
      await fn();
      onChanged();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div>
      <div className="section-header">
        <h2>Interventions</h2>
        <button onClick={() => downloadCsv(session.authHeader, '/api/export/interventions', 'interventions.csv')}>
          Export CSV Interventions
        </button>
      </div>

      {error && <p className="error">{error}</p>}

      <form className="card form-row" onSubmit={handleCreate}>
        <select value={serreId} onChange={(e) => setSerreId(e.target.value)}>
          {serres.map((s) => <option key={s.id} value={s.id}>{s.id} ({s.nom})</option>)}
          {serres.length === 0 && <option value="SERRE_01">SERRE_01</option>}
        </select>
        <input placeholder="Titre" value={titre} onChange={(e) => setTitre(e.target.value)} required />
        <input placeholder="Description" value={description} onChange={(e) => setDescription(e.target.value)} required />
        <button type="submit">Créer</button>
      </form>

      <table>
        <thead>
          <tr>
            <th>Serre</th>
            <th>Titre</th>
            <th>Statut</th>
            <th>Équipe</th>
            <th>Ressource</th>
            <th>Technicien</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {interventions.map((i) => (
            <tr key={i.id}>
              <td>{i.serreId}</td>
              <td>{i.titre}</td>
              <td><StatusBadge status={i.statut} /></td>
              <td>{i.equipeId || '-'}</td>
              <td>{i.ressourceId || '-'}</td>
              <td>{i.technicien || '-'}</td>
              <td className="actions-cell">
                {i.statut === 'EN_ATTENTE' && session.role === 'ADMINISTRATEUR' && (
                  <>
                    <select
                      value={selectedEquipe[i.id] || (equipes[0]?.id ?? '')}
                      onChange={(e) => setSelectedEquipe({ ...selectedEquipe, [i.id]: e.target.value })}
                    >
                      {equipes.map((eq) => <option key={eq.id} value={eq.id}>{eq.nom}</option>)}
                    </select>
                    <select
                      value={selectedRessource[i.id] || ''}
                      onChange={(e) => setSelectedRessource({ ...selectedRessource, [i.id]: e.target.value })}
                    >
                      <option value="">Sans ressource</option>
                      {ressources.map((r) => <option key={r.id} value={r.id}>{r.nom}</option>)}
                    </select>
                    <button onClick={() => runAction(() => assignIntervention(
                      session.authHeader,
                      i.id,
                      selectedEquipe[i.id] || (equipes[0]?.id ?? ''),
                      selectedRessource[i.id] || ''
                    ))}>Affecter</button>
                  </>
                )}
                {i.statut === 'AFFECTEE' && (
                  <button onClick={() => runAction(() => startIntervention(session.authHeader, i.id))}>
                    Prendre en charge
                  </button>
                )}
                {(i.statut === 'AFFECTEE' || i.statut === 'EN_COURS') && (
                  <button onClick={() => runAction(() => closeIntervention(session.authHeader, i.id, 'Clôturée depuis Web'))}>
                    Clôturer
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
