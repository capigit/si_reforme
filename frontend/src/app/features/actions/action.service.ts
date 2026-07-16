import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ActionItem, ActionRequest } from '../../core/models/action.model';

@Injectable({ providedIn: 'root' })
export class ActionService {
  constructor(private readonly http: HttpClient) {}

  list(reformeId: number): Observable<ActionItem[]> {
    return this.http.get<ActionItem[]>(`${environment.apiUrl}/reformes/${reformeId}/actions`);
  }

  create(reformeId: number, request: ActionRequest): Observable<ActionItem> {
    return this.http.post<ActionItem>(`${environment.apiUrl}/reformes/${reformeId}/actions`, request);
  }

  update(reformeId: number, actionId: number, request: ActionRequest): Observable<ActionItem> {
    return this.http.put<ActionItem>(`${environment.apiUrl}/reformes/${reformeId}/actions/${actionId}`, request);
  }
}
