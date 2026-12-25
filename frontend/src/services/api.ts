import {
  Alert,
  Equipe,
  Intervention,
  Mesure,
  Ressource,
  Serre,
  StatsDto,
  ThresholdConfig,
  UserSession
} from '../types';

async function request<T>(url: string, authHeader: string, options: RequestInit = {}): Promise<T> {
  const res = await fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      Authorization: authHeader,
      ...(options.headers || {})
    }
  });
  if (!res.ok) {
    const text = await res.text();
    let msg = `Erreur HTTP ${res.status}`;
    try {
      const parsed = JSON.parse(text);
      if (parsed.error) msg = parsed.error;
    } catch {
      if (text) msg = text;
    }
    throw new Error(msg);
  }
  return res.json();
}

export async function login(username: string, password: string): Promise<UserSession> {
  const authHeader = 'Basic ' + btoa(`${username}:${password}`);
  const data = await request<{ username: string; role: 'ADMINISTRATEUR' | 'TECHNICIEN' }>(
    '/api/auth/me',
    authHeader
  );
  return { username: data.username, role: data.role, authHeader };
}

export function fetchSerres(authHeader: string, id = '', site = '', statut = ''): Promise<Serre[]> {
  const params = new URLSearchParams();
  if (id) params.set('id', id);
  if (site) params.set('site', site);
  if (statut) params.set('statut', statut);
  const q = params.toString();
  return request<Serre[]>(`/api/serres${q ? '?' + q : ''}`, authHeader);
}

export function fetchSerre(authHeader: string, id: string): Promise<Serre> {
  return request<Serre>(`/api/serres/${encodeURIComponent(id)}`, authHeader);
}

export function fetchMesures(authHeader: string, serreId?: string): Promise<Mesure[]> {
  const url = serreId ? `/api/serres/${encodeURIComponent(serreId)}/mesures` : '/api/serres/mesures';
  return request<Mesure[]>(url, authHeader);
}

export function fetchAlerts(authHeader: string, activeOnly = false): Promise<Alert[]> {
  return request<Alert[]>(activeOnly ? '/api/alerts/active' : '/api/alerts', authHeader);
}

export function resolveAlert(authHeader: string, id: string): Promise<Alert> {
  return request<Alert>(`/api/alerts/${encodeURIComponent(id)}/resolve`, authHeader, { method: 'POST' });
}

export function fetchStats(authHeader: string): Promise<StatsDto> {
  return request<StatsDto>('/api/stats', authHeader);
}

export function fetchThresholds(authHeader: string): Promise<ThresholdConfig> {
  return request<ThresholdConfig>('/api/thresholds', authHeader);
}

export function updateThresholds(authHeader: string, config: ThresholdConfig): Promise<ThresholdConfig> {
  return request<ThresholdConfig>('/api/thresholds', authHeader, {
    method: 'PUT',
    body: JSON.stringify(config)
  });
}

export function fetchInterventions(authHeader: string, serreId?: string): Promise<Intervention[]> {
  const q = serreId ? `?serreId=${encodeURIComponent(serreId)}` : '';
  return request<Intervention[]>(`/api/interventions${q}`, authHeader);
}

export function fetchEquipes(authHeader: string): Promise<Equipe[]> {
  return request<Equipe[]>('/api/interventions/equipes', authHeader);
}

export function fetchRessources(authHeader: string): Promise<Ressource[]> {
  return request<Ressource[]>('/api/interventions/ressources', authHeader);
}

export function createIntervention(
  authHeader: string,
  serreId: string,
  titre: string,
  description: string
): Promise<Intervention> {
  return request<Intervention>('/api/interventions', authHeader, {
    method: 'POST',
    body: JSON.stringify({ serreId, titre, description })
  });
}

export function assignIntervention(
  authHeader: string,
  id: string,
  equipeId: string,
  ressourceId: string
): Promise<Intervention> {
  return request<Intervention>(`/api/interventions/${encodeURIComponent(id)}/assign`, authHeader, {
    method: 'POST',
    body: JSON.stringify({ equipeId, ressourceId })
  });
}

export function startIntervention(authHeader: string, id: string): Promise<Intervention> {
  return request<Intervention>(`/api/interventions/${encodeURIComponent(id)}/start`, authHeader, {
    method: 'POST',
    body: JSON.stringify({})
  });
}

export function closeIntervention(authHeader: string, id: string, commentaire: string): Promise<Intervention> {
  return request<Intervention>(`/api/interventions/${encodeURIComponent(id)}/close`, authHeader, {
    method: 'POST',
    body: JSON.stringify({ commentaire })
  });
}

export async function downloadCsv(authHeader: string, path: string, filename: string): Promise<void> {
  const res = await fetch(path, { headers: { Authorization: authHeader } });
  if (!res.ok) throw new Error(`Export impossible (${res.status})`);
  const blob = await res.blob();
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  a.click();
  URL.revokeObjectURL(url);
}
