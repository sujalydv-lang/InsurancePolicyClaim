import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService } from './api.service';
import { Claim, ClaimStatus, Policy } from '../models';
import { MOCK_CLAIMS } from '../mock-data';

// Claim status workflow:
//   SUBMITTED -> UNDER_REVIEW -> APPROVED / REJECTED -> SETTLED
@Injectable({ providedIn: 'root' })
export class ClaimService {
  readonly nextStatuses: Record<ClaimStatus, ClaimStatus[]> = {
    SUBMITTED: ['UNDER_REVIEW'],
    UNDER_REVIEW: ['APPROVED', 'REJECTED'],
    APPROVED: ['SETTLED'],
    REJECTED: [],
    SETTLED: []
  };

  constructor(private api: ApiService) {}

  getAll(): Observable<Claim[]> {
    return this.api.get<Claim[]>('/claims').pipe(
      catchError(() => of([...MOCK_CLAIMS]))
    );
  }

  getById(id: string): Observable<Claim> {
    return this.api.get<Claim>(`/claims/${id}`).pipe(
      catchError(() => of(MOCK_CLAIMS.find(c => c.claimId === id)!))
    );
  }

  create(claim: Claim): Observable<Claim> {
    return this.api.post<Claim>('/claims', claim).pipe(
      catchError(() => of(claim))
    );
  }

  update(id: string, claim: Claim): Observable<Claim> {
    return this.api.put<Claim>(`/claims/${id}`, claim).pipe(
      catchError(() => of(claim))
    );
  }

  updateStatus(id: string, status: ClaimStatus): Observable<Claim> {
    const claim = MOCK_CLAIMS.find(c => c.claimId === id);
    const updated: Claim = claim ? { ...claim, status } : { claimId: id, policyId: '', incidentDate: '', claimedAmount: 0, approvedAmount: 0, status };
    return this.api.put<Claim>(`/claims/${id}`, updated).pipe(
      catchError(() => of(updated))
    );
  }

  delete(id: string): Observable<void> {
    return this.api.delete<void>(`/claims/${id}`).pipe(
      catchError(() => of(undefined))
    );
  }

  // Validation mirrored from the backend: amount > 0 and the incident date
  // must fall within the selected policy start-end dates.
  validate(claim: Claim, policy: Policy | undefined): string | null {
    if (claim.claimedAmount <= 0) {
      return 'Claim amount must be greater than 0.';
    }
    if (!policy) {
      return 'Select a valid policy for this claim.';
    }
    const incident = new Date(claim.incidentDate);
    if (incident < new Date(policy.startDate) || incident > new Date(policy.endDate)) {
      return `Incident date must be within the policy period (${policy.startDate} to ${policy.endDate}).`;
    }
    return null;
  }
}
