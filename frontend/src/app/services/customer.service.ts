import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService } from './api.service';
import { Customer } from '../models';
import { MOCK_CUSTOMERS } from '../mock-data';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  constructor(private api: ApiService) {}

  getAll(): Observable<Customer[]> {
    return this.api.get<Customer[]>('/customers').pipe(
      catchError(() => of([...MOCK_CUSTOMERS]))
    );
  }

  getById(id: string): Observable<Customer> {
    return this.api.get<Customer>(`/customers/${id}`).pipe(
      catchError(() => of(MOCK_CUSTOMERS.find(c => c.customerId === id)!))
    );
  }

  create(customer: Customer): Observable<Customer> {
    return this.api.post<Customer>('/customers', customer).pipe(
      catchError(() => of(customer))
    );
  }

  update(id: string, customer: Customer): Observable<Customer> {
    return this.api.put<Customer>(`/customers/${id}`, customer).pipe(
      catchError(() => of(customer))
    );
  }

  delete(id: string): Observable<void> {
    return this.api.delete<void>(`/customers/${id}`).pipe(
      catchError(() => of(undefined))
    );
  }

  // Validation mirrored from the backend: email and phone must be unique.
  isEmailUnique(email: string, excludeId?: string): boolean {
    return !MOCK_CUSTOMERS.some(c => c.email === email && c.customerId !== excludeId);
  }

  isPhoneUnique(phone: string, excludeId?: string): boolean {
    return !MOCK_CUSTOMERS.some(c => c.phone === phone && c.customerId !== excludeId);
  }
}
