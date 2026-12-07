import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService } from './api.service';
import { Policy } from '../models';
import { MOCK_POLICIES } from '../mock-data';

@Injectable({ providedIn: 'root' })
export class PolicyService {
  constructor(private api: ApiService) {}

  getAll(): Observable<Policy[]> {
    return this.api.get<Policy[]>('/policies').pipe(
      catchError(() => of([...MOCK_POLICIES]))
    );
  }

  getById(id: string): Observable<Policy> {
    return this.api.get<Policy>(`/policies/${id}`).pipe(
      catchError(() => of(MOCK_POLICIES.find(p => p.policyId === id)!))
    );
  }

  create(policy: Policy): Observable<Policy> {
    return this.api.post<Policy>('/policies', policy).pipe(
      catchError(() => of(policy))
    );
  }

  update(id: string, policy: Policy): Observable<Policy> {
    return this.api.put<Policy>(`/policies/${id}`, policy).pipe(
      catchError(() => of(policy))
    );
  }

  delete(id: string): Observable<void> {
    return this.api.delete<void>(`/policies/${id}`).pipe(
      catchError(() => of(undefined))
    );
  }

  // Validation mirrored from the backend.
  validate(policy: Policy): string | null {
    if (policy.premium <= 0) {
      return 'Premium must be greater than 0.';
    }
    if (policy.sumInsured <= policy.premium) {
      return 'Sum insured must be greater than the premium.';
    }
    if (new Date(policy.endDate) <= new Date(policy.startDate)) {
      return 'End date must be after the start date.';
    }
    return null;
  }
}
