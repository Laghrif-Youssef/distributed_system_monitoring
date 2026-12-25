export type Role = 'ADMINISTRATEUR' | 'TECHNICIEN';

export type SerreStatus = 'NORMALE' | 'ALERTE' | 'INACTIVE' | 'PANNE_CAPTEUR';
export type AlertStatus = 'ACTIVE' | 'RESOLUE';
export type InterventionStatus = 'EN_ATTENTE' | 'AFFECTEE' | 'EN_COURS' | 'CLOTUREE';

export interface UserSession {
  username: string;
  role: Role;
  authHeader: string;
}

export interface Mesure {
  serreId: string;
  temperature: number;
  humiditeAir: number;
  humiditeSol: number;
  timestamp: string;
}

export interface Serre {
  id: string;
  nom: string;
  site: string;
  surface: number;
  statut: SerreStatus;
  derniereMesure: Mesure | null;
  dernierMessage: string | null;
}

export interface Alert {
  id: string;
  serreId: string;
  capteur: string | null;
  type: string;
  statut: AlertStatus;
  valeur: number | null;
  seuil: number | null;
  message: string;
  dateCreation: string;
  dateResolution: string | null;
}

export interface ThresholdConfig {
  tempMin: number;
  tempMax: number;
  humiditeAirMin: number;
  humiditeAirMax: number;
  humiditeSolMin: number;
  humiditeSolMax: number;
}

export interface Equipe {
  id: string;
  nom: string;
  specialite: string;
}

export interface Ressource {
  id: string;
  nom: string;
  type: string;
}

export interface Intervention {
  id: string;
  serreId: string;
  titre: string;
  description: string;
  statut: InterventionStatus;
  equipeId: string | null;
  ressourceId: string | null;
  technicien: string | null;
  dateCreation: string;
  dateAffectation: string | null;
  datePriseEnCharge: string | null;
  dateCloture: string | null;
  commentaireCloture: string | null;
}

export interface StatsDto {
  totalSerres: number;
  serresNormales: number;
  serresEnAlerte: number;
  serresInactives: number;
  serresEnPanne: number;
  alertesActives: number;
  interventionsEnAttente: number;
  interventionsEnCours: number;
  interventionsCloturees: number;
  totalMesuresHistorique: number;
}

export interface WsNotification {
  type: string;
  serreId: string;
  message: string;
  timestamp: string;
}
