import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService } from './api.service';
import { InsuranceProduct } from '../models';
import { MOCK_PRODUCTS } from '../mock-data';

@Injectable({ providedIn: 'root' })
export class ProductService {
  constructor(private api: ApiService) {}

  getAll(): Observable<InsuranceProduct[]> {
    return this.api.get<InsuranceProduct[]>('/insurance-products').pipe(
      catchError(() => of([...MOCK_PRODUCTS]))
    );
  }

  getById(id: string): Observable<InsuranceProduct> {
    return this.api.get<InsuranceProduct>(`/insurance-products/${id}`).pipe(
      catchError(() => of(MOCK_PRODUCTS.find(p => p.productId === id)!))
    );
  }

  create(product: InsuranceProduct): Observable<InsuranceProduct> {
    return this.api.post<InsuranceProduct>('/insurance-products', product).pipe(
      catchError(() => of(product))
    );
  }

  update(id: string, product: InsuranceProduct): Observable<InsuranceProduct> {
    return this.api.put<InsuranceProduct>(`/insurance-products/${id}`, product).pipe(
      catchError(() => of(product))
    );
  }

  delete(id: string): Observable<void> {
    return this.api.delete<void>(`/insurance-products/${id}`).pipe(
      catchError(() => of(undefined))
    );
  }
}
