import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { StatutReforme } from '../../core/models/reforme.model';

export interface ReportFilters {
  poleId?: number | null;
  statut?: StatutReforme | null;
  axeId?: number | null;
}

@Injectable({ providedIn: 'root' })
export class ReportService {
  constructor(private readonly http: HttpClient) {}

  exportExcel(filters: ReportFilters): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/reports/reformes/export/excel`, {
      params: this.toParams(filters),
      responseType: 'blob',
    });
  }

  exportSynthesePdf(reformeId: number): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/reports/reformes/${reformeId}/export/pdf`, {
      responseType: 'blob',
    });
  }

  exportGlobalPdf(filters: ReportFilters): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/reports/reformes/export/pdf/global`, {
      params: this.toParams(filters),
      responseType: 'blob',
    });
  }

  triggerDownload(blob: Blob, filename: string): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    window.URL.revokeObjectURL(url);
  }

  private toParams(filters: ReportFilters): HttpParams {
    let params = new HttpParams();
    if (filters.poleId != null) params = params.set('poleId', filters.poleId);
    if (filters.statut) params = params.set('statut', filters.statut);
    if (filters.axeId != null) params = params.set('axeId', filters.axeId);
    return params;
  }
}
