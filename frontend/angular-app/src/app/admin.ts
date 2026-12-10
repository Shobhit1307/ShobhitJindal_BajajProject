import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators as V } from '@angular/forms';
import { Product, Screen } from './api';
@Component({
  imports: [ReactiveFormsModule],
  template: ` <small>ADMIN / CATALOGUE</small>
    <h1>Product management</h1>
    <p>Edit terms, deactivate a product or remove one that has never been reserved.</p>
    <div class="tablebox">
      <table>
        <thead>
          <tr>
            <th>Code</th>
            <th>Product</th>
            <th>Annual rate</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          @for (p of products; track p.id) {
            <tr>
              <td>{{ p.productCode }}</td>
              <td>{{ p.productName }}</td>
              <td>{{ p.annualInterestRate }}%</td>
              <td>{{ p.active ? 'Active' : 'Inactive' }}</td>
              <td>
                <button class="plain" (click)="edit(p)">Edit</button>
                <button class="warning" [disabled]="p.reserved || busy" (click)="remove(p)">
                  Delete
                </button>
              </td>
            </tr>
          } @empty {
            <tr>
              <td colspan="5">No products.</td>
            </tr>
          }
        </tbody>
      </table>
    </div>
    <section class="formcard">
      <h2>{{ editing ? 'Edit product' : 'Create product' }}</h2>
      <form [formGroup]="form" (ngSubmit)="save()">
        <div class="formgrid">
          @for (f of fields; track f.key) {
            <label>{{ f.label }}<input [type]="f.kind" [formControlName]="f.key" /></label>
          }
          <label
            >Category<select formControlName="category">
              <option>Personal Loan</option>
              <option>Education Loan</option>
              <option>Home Improvement Loan</option>
            </select></label
          ><label>Active<input type="checkbox" formControlName="active" /></label>
        </div>
        <div class="actions">
          <button [disabled]="form.invalid || busy">Save product</button
          ><button type="button" class="plain" (click)="reset()">Clear</button>
        </div>
      </form>
    </section>
    <p role="alert">{{ error }}</p>
    <p role="status">{{ busy ? 'Loading…' : notice }}</p>`,
})
export class Management extends Screen {
  products: Product[] = [];
  editing = 0;
  fields = [
    ['productCode', 'Product code', 'text'],
    ['productName', 'Name', 'text'],
    ['description', 'Description', 'text'],
    ['annualInterestRate', 'Annual rate (%)', 'number'],
    ['minAmount', 'Minimum amount', 'number'],
    ['maxAmount', 'Maximum amount', 'number'],
    ['minTenureMonths', 'Minimum months', 'number'],
    ['maxTenureMonths', 'Maximum months', 'number'],
  ].map(([key, label, kind]) => ({ key, label, kind }));
  form = inject(FormBuilder).nonNullable.group({
    productCode: ['', [V.required, V.pattern(/^[A-Z0-9_-]{2,32}$/)]],
    productName: ['', V.required],
    description: ['', V.required],
    category: 'Personal Loan',
    annualInterestRate: [10, [V.required, V.min(0), V.max(60)]],
    minAmount: [1000, V.min(1)],
    maxAmount: [100000, V.min(1)],
    minTenureMonths: [3, V.min(1)],
    maxTenureMonths: [60, V.max(360)],
    active: true,
  });
  ngOnInit() {
    this.load();
  }
  load() {
    return this.run(
      this.api.get<Product[]>('/loan-products/management/all'),
      (v) => (this.products = v),
    );
  }
  edit(p: Product) {
    this.editing = p.id;
    this.form.patchValue(p);
  }
  reset() {
    this.editing = 0;
    this.form.reset();
  }
  async save() {
    let b = this.form.getRawValue();
    await this.run(
      this.editing
        ? this.api.put('/loan-products/' + this.editing, b)
        : this.api.post('/loan-products', b),
      () => this.reset(),
    );
    if (!this.error) {
      await this.load();
      this.notice = 'Product saved.';
      this.cd.markForCheck();
    }
  }
  async remove(p: Product) {
    if (!confirm('Delete ' + p.productName + '?')) return;
    await this.run(this.api.delete('/loan-products/' + p.id), () => this.reset());
    if (!this.error) {
      await this.load();
      this.notice = 'Unused product deleted.';
      this.cd.markForCheck();
    }
  }
}
@Component({
  template: ` <small>ADMIN / DIRECTORY</small>
    <h1>Customer overview</h1>
    <p>Fictional profiles registered in this workspace.</p>
    <div class="tablebox">
      <table>
        <thead>
          <tr>
            <th>Customer</th>
            <th>Name</th>
            <th>City</th>
            <th>Employment</th>
          </tr>
        </thead>
        <tbody>
          @for (c of customers; track c.id) {
            <tr>
              <td>#{{ c.id }}</td>
              <td>{{ c.name }}</td>
              <td>{{ c.city }}</td>
              <td>{{ c.employmentType }}</td>
            </tr>
          } @empty {
            <tr>
              <td colspan="4">No profiles yet.</td>
            </tr>
          }
        </tbody>
      </table>
    </div>
    <p role="status">{{ busy ? 'Loading…' : error }}</p>`,
})
export class Customers extends Screen {
  customers: { id: number; name: string; city: string; employmentType: string }[] = [];
  ngOnInit() {
    this.run(
      this.api.get<typeof this.customers>('/customers/summary'),
      (v) => (this.customers = v),
    );
  }
}
