import { UserSummary } from '../models/user.model';

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  user: UserSummary;
}

export interface LoginRequest {
  email: string;
  motDePasse: string;
}
