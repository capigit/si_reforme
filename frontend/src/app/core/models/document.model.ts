export interface DocumentItem {
  id: number;
  nomFichier: string;
  typeMime: string | null;
  taille: number | null;
  reformeId: number | null;
  actionId: number | null;
  uploadeParNom: string | null;
  dateUpload: string;
}
