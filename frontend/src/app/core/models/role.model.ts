export type Role = 'ADMIN' | 'SECRETAIRE_EXECUTIF' | 'CHEF_POLE' | 'ASSISTANT_TECHNIQUE' | 'LECTEUR';

export const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Administrateur système',
  SECRETAIRE_EXECUTIF: 'Secrétaire Exécutif',
  CHEF_POLE: 'Chef de Pôle',
  ASSISTANT_TECHNIQUE: 'Assistant technique',
  LECTEUR: 'Lecteur',
};

export const ALL_ROLES: Role[] = ['ADMIN', 'SECRETAIRE_EXECUTIF', 'CHEF_POLE', 'ASSISTANT_TECHNIQUE', 'LECTEUR'];

/** Utilisé dans les templates (ex. *matCellDef) où le type de la ligne n'est pas toujours inféré précisément. */
export function getRoleLabel(role: Role): string {
  return ROLE_LABELS[role];
}
