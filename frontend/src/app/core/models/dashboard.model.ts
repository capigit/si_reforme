import { StatutReforme } from './reforme.model';

export interface StatutCount {
  statut: StatutReforme;
  total: number;
}

export interface PoleAvancement {
  poleId: number;
  poleNom: string;
  total: number;
  avancementMoyen: number;
}

export interface AxeProgression {
  axeId: number;
  axeNom: string;
  total: number;
  avancementMoyen: number;
}

export interface DashboardSummary {
  totalReformes: number;
  totalActions: number;
  avancementMoyen: number;
  actionsEnRetard: number;
  reformesParStatut: StatutCount[];
  reformesParPole: PoleAvancement[];
  progressionParAxe: AxeProgression[];
}
