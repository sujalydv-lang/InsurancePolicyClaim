import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { InsuranceProduct } from '../../models';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './products.component.html',
  styleUrl: './products.component.css'
})
export class ProductsComponent implements OnInit {
  products: InsuranceProduct[] = [];
  search = '';
  error = '';
  message = '';
  editing: InsuranceProduct | null = null;
  form: InsuranceProduct = this.emptyForm();
  categories = ['Health', 'Motor', 'Life', 'Travel', 'Home'];

  constructor(private productService: ProductService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.productService.getAll().subscribe(list => { this.products = list; });
  }

  emptyForm(): InsuranceProduct {
    return { productId: '', productName: '', category: 'Health', basePremium: 0, active: true };
  }

  get filtered(): InsuranceProduct[] {
    const q = this.search.trim().toLowerCase();
    if (!q) { return this.products; }
    return this.products.filter(p =>
      p.productName.toLowerCase().includes(q) ||
      p.category.toLowerCase().includes(q) ||
      p.productId.toLowerCase().includes(q)
    );
  }

  startAdd(): void {
    this.editing = null;
    this.form = this.emptyForm();
    this.error = '';
  }

  startEdit(product: InsuranceProduct): void {
    this.editing = product;
    this.form = { ...product };
    this.error = '';
  }

  save(): void {
    this.error = '';
    this.message = '';
    if (!this.form.productName.trim()) {
      this.error = 'Product name is required.';
      return;
    }
    if (this.form.basePremium <= 0) {
      this.error = 'Base premium must be greater than 0.';
      return;
    }
    if (this.editing) {
      this.productService.update(this.editing.productId, this.form).subscribe(() => {
        this.message = 'Product updated.';
        this.load();
        this.form = this.emptyForm();
        this.editing = null;
      });
    } else {
      if (!this.form.productId.trim()) {
        this.form.productId = 'PROD-' + String(this.products.length + 1).padStart(2, '0');
      }
      this.productService.create(this.form).subscribe(() => {
        this.message = 'Product added.';
        this.load();
        this.form = this.emptyForm();
      });
    }
  }

  remove(product: InsuranceProduct): void {
    if (!confirm(`Delete product ${product.productName}?`)) { return; }
    this.productService.delete(product.productId).subscribe(() => {
      this.products = this.products.filter(p => p.productId !== product.productId);
      this.message = 'Product deleted.';
    });
  }
}
