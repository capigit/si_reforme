import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/models/page.model';
import { UserCreateRequest, UserResponse, UserUpdateRequest } from '../../core/models/user.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly baseUrl = `${environment.apiUrl}/users`;

  constructor(private readonly http: HttpClient) {}

  directory(): Observable<UserResponse[]> {
    return this.http.get<UserResponse[]>(`${this.baseUrl}/directory`);
  }

  list(page = 0, size = 50): Observable<PageResponse<UserResponse>> {
    const params = new HttpParams().set('page', page).set('size', size).set('sort', 'nom,asc');
    return this.http.get<PageResponse<UserResponse>>(this.baseUrl, { params });
  }

  create(request: UserCreateRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>(this.baseUrl, request);
  }

  update(id: number, request: UserUpdateRequest): Observable<UserResponse> {
    return this.http.put<UserResponse>(`${this.baseUrl}/${id}`, request);
  }

  changePassword(id: number, motDePasse: string): Observable<UserResponse> {
    return this.http.patch<UserResponse>(`${this.baseUrl}/${id}/password`, { motDePasse });
  }

  activate(id: number): Observable<UserResponse> {
    return this.http.patch<UserResponse>(`${this.baseUrl}/${id}/activer`, {});
  }

  deactivate(id: number): Observable<UserResponse> {
    return this.http.patch<UserResponse>(`${this.baseUrl}/${id}/desactiver`, {});
  }
}
