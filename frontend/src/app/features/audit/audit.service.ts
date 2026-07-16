import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuditLogItem } from '../../core/models/audit.model';
import { PageResponse } from '../../core/models/page.model';

@Injectable({ providedIn: 'root' })
export class AuditService {
  constructor(private readonly http: HttpClient) {}

  list(page = 0, size = 25): Observable<PageResponse<AuditLogItem>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<AuditLogItem>>(`${environment.apiUrl}/audit-logs`, { params });
  }
}
