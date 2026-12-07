import { Routes, CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './services/auth.service';
import { LoginComponent } from './components/login/login.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { CustomersComponent } from './components/customers/customers.component';
import { ProductsComponent } from './components/products/products.component';
import { PoliciesComponent } from './components/policies/policies.component';
import { PolicyDetailComponent } from './components/policy-detail/policy-detail.component';
import { ClaimsComponent } from './components/claims/claims.component';
import { DocumentsComponent } from './components/documents/documents.component';

// Simple guard: only a logged-in flag in local storage is checked.
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isLoggedIn()) {
    return true;
  }
  return router.createUrlTree(['/login']);
};

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'customers', component: CustomersComponent, canActivate: [authGuard] },
  { path: 'products', component: ProductsComponent, canActivate: [authGuard] },
  { path: 'policies', component: PoliciesComponent, canActivate: [authGuard] },
  { path: 'policies/:id', component: PolicyDetailComponent, canActivate: [authGuard] },
  { path: 'claims', component: ClaimsComponent, canActivate: [authGuard] },
  { path: 'documents', component: DocumentsComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '/dashboard' }
];
