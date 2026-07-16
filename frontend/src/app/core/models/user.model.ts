import { Role } from './role.model';

export interface UserSummary {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  poleId: number | null;
  poleNom: string | null;
}

export interface UserResponse extends UserSummary {
  actif: boolean;
  derniereConnexion: string | null;
  createdAt: string;
}

export interface UserCreateRequest {
  nom: string;
  prenom: string;
  email: string;
  motDePasse: string;
  role: Role;
  poleId: number | null;
}

export interface UserUpdateRequest {
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  poleId: number | null;
}
