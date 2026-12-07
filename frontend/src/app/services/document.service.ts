import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService } from './api.service';
import { ClaimDocument, DocumentStatus } from '../models';
import { MOCK_DOCUMENTS } from '../mock-data';

// Document verification workflow: PENDING -> VERIFIED / REJECTED
@Injectable({ providedIn: 'root' })
export class DocumentService {
  constructor(private api: ApiService) {}

  getAll(): Observable<ClaimDocument[]> {
    return this.api.get<ClaimDocument[]>('/claim-documents').pipe(
      catchError(() => of([...MOCK_DOCUMENTS]))
    );
  }

  getById(id: string): Observable<ClaimDocument> {
    return this.api.get<ClaimDocument>(`/claim-documents/${id}`).pipe(
      catchError(() => of(MOCK_DOCUMENTS.find(d => d.documentId === id)!))
    );
  }

  getByClaim(claimId: string): Observable<ClaimDocument[]> {
    return this.api.get<ClaimDocument[]>(`/claim-documents?claimId=${claimId}`).pipe(
      catchError(() => of(MOCK_DOCUMENTS.filter(d => d.claimId === claimId)))
    );
  }

  create(document: ClaimDocument): Observable<ClaimDocument> {
    return this.api.post<ClaimDocument>('/claim-documents', document).pipe(
      catchError(() => of(document))
    );
  }

  update(id: string, document: ClaimDocument): Observable<ClaimDocument> {
    return this.api.put<ClaimDocument>(`/claim-documents/${id}`, document).pipe(
      catchError(() => of(document))
    );
  }

  updateStatus(id: string, status: DocumentStatus): Observable<ClaimDocument> {
    const doc = MOCK_DOCUMENTS.find(d => d.documentId === id);
    const updated: ClaimDocument = doc
      ? { ...doc, status }
      : { documentId: id, claimId: '', documentName: '', documentNumber: '', status };
    return this.api.put<ClaimDocument>(`/claim-documents/${id}`, updated).pipe(
      catchError(() => of(updated))
    );
  }

  delete(id: string): Observable<void> {
    return this.api.delete<void>(`/claim-documents/${id}`).pipe(
      catchError(() => of(undefined))
    );
  }
}
