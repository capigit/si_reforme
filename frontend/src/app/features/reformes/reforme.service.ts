import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../../core/models/page.model';
import { Reforme, ReformeRequest, StatutReforme } from '../../core/models/reforme.model';

export interface ReformeFilters {
  poleId?: number | null;
  statut?: StatutReforme | null;
  axeId?: number | null;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class ReformeService {
  private readonly baseUrl = `${environment.apiUrl}/reformes`;

  constructor(private readonly http: HttpClient) {}

  list(filters: ReformeFilters): Observable<PageResponse<Reforme>> {
    let params = new HttpParams()
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 20)
      .set('sort', 'updatedAt,desc');
    if (filters.poleId != null) params = params.set('poleId', filters.poleId);
    if (filters.statut) params = params.set('statut', filters.statut);
    if (filters.axeId != null) params = params.set('axeId', filters.axeId);
    return this.http.get<PageResponse<Reforme>>(this.baseUrl, { params });
  }

  get(id: number): Observable<Reforme> {
    return this.http.get<Reforme>(`${this.baseUrl}/${id}`);
  }

  create(request: ReformeRequest): Observable<Reforme> {
    return this.http.post<Reforme>(this.baseUrl, request);
  }

  update(id: number, request: ReformeRequest): Observable<Reforme> {
    return this.http.put<Reforme>(`${this.baseUrl}/${id}`, request);
  }
}
