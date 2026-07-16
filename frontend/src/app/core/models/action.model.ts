export type EtatExecution = 'NON_DEMARREE' | 'EN_COURS' | 'TERMINEE' | 'EN_RETARD';

export const ETAT_EXECUTION_LABELS: Record<EtatExecution, string> = {
  NON_DEMARREE: 'Non démarrée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  EN_RETARD: 'En retard',
};

export const ALL_ETATS_EXECUTION: EtatExecution[] = ['NON_DEMARREE', 'EN_COURS', 'TERMINEE', 'EN_RETARD'];

/** Utilisé dans les templates (ex. *matCellDef) où le type de la ligne n'est pas toujours inféré précisément. */
export function getEtatExecutionLabel(etat: EtatExecution): string {
  return ETAT_EXECUTION_LABELS[etat];
}

export interface ActionItem {
  id: number;
  reformeId: number;
  intitule: string;
  description: string | null;
  responsableId: number | null;
  responsableNom: string | null;
  echeance: string | null;
  indicateurAssocie: string | null;
  etatExecution: EtatExecution;
  commentaires: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface ActionRequest {
  intitule: string;
  description: string | null;
  responsableId: number | null;
  echeance: string | null;
  indicateurAssocie: string | null;
  etatExecution: EtatExecution;
  commentaires: string | null;
}
