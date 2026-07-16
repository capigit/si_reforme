export interface AuditLogItem {
  id: number;
  utilisateurId: number | null;
  action: string;
  entite: string | null;
  entiteId: number | null;
  dateAction: string;
  details: string | null;
  adresseIp: string | null;
}
