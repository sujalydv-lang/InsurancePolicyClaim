import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../models';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './customers.component.html',
  styleUrl: './customers.component.css'
})
export class CustomersComponent implements OnInit {
  customers: Customer[] = [];
  search = '';
  error = '';
  message = '';
  editing: Customer | null = null;
  form: Customer = this.emptyForm();

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.customerService.getAll().subscribe(list => { this.customers = list; });
  }

  emptyForm(): Customer {
    return { customerId: '', name: '', email: '', phone: '', address: '', dateOfBirth: '' };
  }

  get filtered(): Customer[] {
    const q = this.search.trim().toLowerCase();
    if (!q) { return this.customers; }
    return this.customers.filter(c =>
      c.name.toLowerCase().includes(q) ||
      c.email.toLowerCase().includes(q) ||
      c.customerId.toLowerCase().includes(q) ||
      c.phone.includes(q)
    );
  }

  startAdd(): void {
    this.editing = null;
    this.form = this.emptyForm();
    this.error = '';
  }

  startEdit(customer: Customer): void {
    this.editing = customer;
    this.form = { ...customer };
    this.error = '';
  }

  save(): void {
    this.error = '';
    this.message = '';
    if (!this.form.name.trim() || !this.form.email.trim() || !this.form.phone.trim()) {
      this.error = 'Name, email and phone are required.';
      return;
    }
    if (!this.customerService.isEmailUnique(this.form.email, this.form.customerId || undefined)) {
      this.error = 'This email is already registered to another customer.';
      return;
    }
    if (!this.customerService.isPhoneUnique(this.form.phone, this.form.customerId || undefined)) {
      this.error = 'This phone number is already registered to another customer.';
      return;
    }
    if (this.editing) {
      this.customerService.update(this.editing.customerId, this.form).subscribe(() => {
        this.message = 'Customer updated.';
        this.load();
        this.form = this.emptyForm();
        this.editing = null;
      });
    } else {
      if (!this.form.customerId.trim()) {
        this.form.customerId = 'CUST-' + String(this.customers.length + 1).padStart(3, '0');
      }
      this.customerService.create(this.form).subscribe(() => {
        this.message = 'Customer added.';
        this.load();
        this.form = this.emptyForm();
      });
    }
  }

  remove(customer: Customer): void {
    if (!confirm(`Delete customer ${customer.name}?`)) { return; }
    this.customerService.delete(customer.customerId).subscribe(() => {
      this.customers = this.customers.filter(c => c.customerId !== customer.customerId);
      this.message = 'Customer deleted.';
    });
  }
}
