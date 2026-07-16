export type StatutReforme = 'NON_DEMARREE' | 'EN_COURS' | 'ACHEVEE' | 'EN_RETARD' | 'SUSPENDUE';

export const STATUT_REFORME_LABELS: Record<StatutReforme, string> = {
  NON_DEMARREE: 'Non démarrée',
  EN_COURS: 'En cours',
  ACHEVEE: 'Achevée',
  EN_RETARD: 'En retard',
  SUSPENDUE: 'Suspendue',
};

export const ALL_STATUTS_REFORME: StatutReforme[] = [
  'NON_DEMARREE',
  'EN_COURS',
  'ACHEVEE',
  'EN_RETARD',
  'SUSPENDUE',
];

/** Utilisé dans les templates (ex. *matCellDef) où le type de la ligne n'est pas toujours inféré précisément. */
export function getStatutReformeLabel(statut: StatutReforme): string {
  return STATUT_REFORME_LABELS[statut];
}

export interface Reforme {
  id: number;
  intitule: string;
  description: string | null;
  axeStrategiqueId: number | null;
  axeStrategiqueNom: string | null;
  poleId: number;
  poleNom: string;
  structurePorteuseId: number | null;
  structurePorteuseNom: string | null;
  responsableId: number | null;
  responsableNom: string | null;
  dateDebut: string | null;
  dateFinPrevue: string | null;
  dateFinReelle: string | null;
  statut: StatutReforme;
  niveauAvancement: number;
  createdAt: string;
  updatedAt: string;
}

export interface ReformeRequest {
  intitule: string;
  description: string | null;
  axeStrategiqueId: number | null;
  poleId: number;
  structurePorteuseId: number | null;
  responsableId: number | null;
  dateDebut: string | null;
  dateFinPrevue: string | null;
  dateFinReelle: string | null;
  statut: StatutReforme;
  niveauAvancement: number;
}
