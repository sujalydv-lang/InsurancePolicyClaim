import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { PolicyService } from '../../services/policy.service';
import { CustomerService } from '../../services/customer.service';
import { ProductService } from '../../services/product.service';
import { Policy, Customer, InsuranceProduct } from '../../models';

@Component({
  selector: 'app-policies',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './policies.component.html',
  styleUrl: './policies.component.css'
})
export class PoliciesComponent implements OnInit {
  policies: Policy[] = [];
  customers: Customer[] = [];
  products: InsuranceProduct[] = [];
  error = '';
  message = '';
  form: Policy = this.emptyForm();

  constructor(
    private policyService: PolicyService,
    private customerService: CustomerService,
    private productService: ProductService
  ) {}

  ngOnInit(): void {
    this.policyService.getAll().subscribe(list => { this.policies = list; });
    this.customerService.getAll().subscribe(list => { this.customers = list; });
    this.productService.getAll().subscribe(list => { this.products = list; });
  }

  emptyForm(): Policy {
    return { policyId: '', customerId: '', productId: '', startDate: '', endDate: '', premium: 0, sumInsured: 0, status: 'ACTIVE' };
  }

  customerName(id: string): string {
    return this.customers.find(c => c.customerId === id)?.name ?? id;
  }

  productName(id: string): string {
    return this.products.find(p => p.productId === id)?.productName ?? id;
  }

  save(): void {
    this.error = '';
    this.message = '';
    const validationError = this.policyService.validate(this.form);
    if (validationError) {
      this.error = validationError;
      return;
    }
    if (!this.form.policyId.trim()) {
      const next = 1001 + this.policies.length;
      this.form.policyId = 'POL-' + next;
    }
    this.policyService.create(this.form).subscribe(() => {
      this.message = 'Policy registered.';
      this.policyService.getAll().subscribe(list => { this.policies = list; });
      this.form = this.emptyForm();
    });
  }

  remove(policy: Policy): void {
    if (!confirm(`Delete policy ${policy.policyId}?`)) { return; }
    this.policyService.delete(policy.policyId).subscribe(() => {
      this.policies = this.policies.filter(p => p.policyId !== policy.policyId);
      this.message = 'Policy deleted.';
    });
  }
}
