import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DocumentItem } from '../../core/models/document.model';

@Injectable({ providedIn: 'root' })
export class DocumentService {
  constructor(private readonly http: HttpClient) {}

  list(reformeId: number): Observable<DocumentItem[]> {
    return this.http.get<DocumentItem[]>(`${environment.apiUrl}/reformes/${reformeId}/documents`);
  }

  upload(reformeId: number, file: File, actionId?: number): Observable<DocumentItem> {
    const formData = new FormData();
    formData.append('fichier', file);
    let url = `${environment.apiUrl}/reformes/${reformeId}/documents`;
    if (actionId) {
      url += `?actionId=${actionId}`;
    }
    return this.http.post<DocumentItem>(url, formData);
  }

  downloadUrl(documentId: number): string {
    return `${environment.apiUrl}/documents/${documentId}/download`;
  }

  download(documentId: number): Observable<Blob> {
    return this.http.get(this.downloadUrl(documentId), { responseType: 'blob' });
  }
}
