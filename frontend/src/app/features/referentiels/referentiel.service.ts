import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AxeStrategique, Pole, StructurePorteuse } from '../../core/models/referentiel.model';

@Injectable({ providedIn: 'root' })
export class ReferentielService {
  constructor(private readonly http: HttpClient) {}

  listPoles(): Observable<Pole[]> {
    return this.http.get<Pole[]>(`${environment.apiUrl}/poles`);
  }

  createPole(request: { nom: string; description: string | null }): Observable<Pole> {
    return this.http.post<Pole>(`${environment.apiUrl}/poles`, request);
  }

  updatePole(id: number, request: { nom: string; description: string | null }): Observable<Pole> {
    return this.http.put<Pole>(`${environment.apiUrl}/poles/${id}`, request);
  }

  listAxes(): Observable<AxeStrategique[]> {
    return this.http.get<AxeStrategique[]>(`${environment.apiUrl}/axes-strategiques`);
  }

  createAxe(request: { nom: string; description: string | null }): Observable<AxeStrategique> {
    return this.http.post<AxeStrategique>(`${environment.apiUrl}/axes-strategiques`, request);
  }

  updateAxe(id: number, request: { nom: string; description: string | null }): Observable<AxeStrategique> {
    return this.http.put<AxeStrategique>(`${environment.apiUrl}/axes-strategiques/${id}`, request);
  }

  listStructures(): Observable<StructurePorteuse[]> {
    return this.http.get<StructurePorteuse[]>(`${environment.apiUrl}/structures-porteuses`);
  }

  createStructure(request: { nom: string; sigle: string | null }): Observable<StructurePorteuse> {
    return this.http.post<StructurePorteuse>(`${environment.apiUrl}/structures-porteuses`, request);
  }

  updateStructure(id: number, request: { nom: string; sigle: string | null }): Observable<StructurePorteuse> {
    return this.http.put<StructurePorteuse>(`${environment.apiUrl}/structures-porteuses/${id}`, request);
  }
}
