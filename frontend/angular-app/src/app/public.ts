import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators as V } from '@angular/forms';
import { Product, Screen, Session } from './api';
@Component({
  imports: [RouterLink],
  template: ` <section class="hero">
      <div>
        <small>LOAN ORIGINATION & SERVICING</small>
        <h1>A clearer path<br />from loan to <em>repayment.</em></h1>
        <p>
          Explore illustrative terms, follow your application and manage each installment in one
          place.
        </p>
        <a class="button" routerLink="/products">Explore products ↗</a>
      </div>
      <aside class="journey">
        <small>THE LOAN JOURNEY</small>
        <ol>
          <li><b>Find your product</b><span>Compare limits and estimate an EMI</span></li>
          <li><b>Track the decision</b><span>See every review milestone</span></li>
          <li><b>Manage repayments</b><span>Follow your schedule to closure</span></li>
        </ol>
      </aside>
    </section>
    <div class="section-title">
      <small>WORKSPACE</small>
      <h2>Designed around your role</h2>
    </div>
    <div class="cards">
      <article>
        <small>01 / CUSTOMER</small>
        <h3>Apply and repay</h3>
        <p>Complete your profile and follow a loan from submission through its last payment.</p>
      </article>
      <article>
        <small>02 / LOAN OFFICER</small>
        <h3>Review with context</h3>
        <p>Review applicant snapshots and record a reason for each decision.</p>
      </article>
      <article>
        <small>03 / ADMIN</small>
        <h3>Maintain the catalogue</h3>
        <p>Publish illustrative products and oversee application activity.</p>
      </article>
    </div>`,
})
export class Home {}
@Component({
  imports: [ReactiveFormsModule, RouterLink],
  template: ` <div class="formcard narrow">
    <small>ACCESS / LOANFLOW</small>
    <h1>{{ register ? 'Create an account' : 'Welcome back' }}</h1>
    <p>
      {{
        register
          ? 'Create your customer account, then complete your profile.'
          : 'Sign in to your role-based workspace.'
      }}
    </p>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <fieldset disabled [disabled]="!interactive()" class="form-fields">
        <small>* Required fields</small>
        <label
          ><span>Email<i class="required-mark" aria-hidden="true"></i></span
          ><input required type="email" autocomplete="username" formControlName="email" /></label
        ><label
          ><span>Password<i class="required-mark" aria-hidden="true"></i></span
          ><input
            required
            type="password"
            [autocomplete]="register ? 'new-password' : 'current-password'"
            formControlName="password" /></label
        ><small>Use 10–72 characters.</small>
        <button [disabled]="form.invalid || busy">
          {{ busy ? 'Please wait…' : register ? 'Register' : 'Sign in' }}
        </button>
      </fieldset>
    </form>
    <p role="alert">{{ error }}</p>
    <p role="status">{{ notice }}</p>
    <a [routerLink]="register ? '/login' : '/register'">{{
      register ? 'Go to sign in' : 'Create a customer account'
    }}</a>
  </div>`,
})
export class Access extends Screen {
  register = inject(ActivatedRoute).snapshot.data['register'] === true;
  form = inject(FormBuilder).nonNullable.group({
    email: ['', [V.required, V.email]],
    password: ['', [V.required, V.minLength(10), V.maxLength(72)]],
  });
  submit() {
    if (this.form.invalid || this.busy) return;
    this.run(
      this.api.post<Session>(
        this.register ? '/auth/register' : '/auth/login',
        this.form.getRawValue(),
      ),
      (session) => {
        this.auth.save(session);
        this.router.navigateByUrl(this.register ? '/profile' : '/dashboard');
      },
    );
  }
}
@Component({
  imports: [ReactiveFormsModule, RouterLink],
  template: ` <small>EXPLORE / CATALOGUE</small>
    <h1>Loan products</h1>
    <p>Compare illustrative rates, amounts and repayment terms.</p>
    <form class="filters" [formGroup]="form" (ngSubmit)="load()">
      <label>Product name<input formControlName="q" placeholder="Search products" /></label
      ><label
        >Category<select formControlName="category">
          <option value="">All categories</option>
          @for (c of categories; track c) {
            <option>{{ c }}</option>
          }
        </select></label
      ><button>Search</button>
    </form>
    <p role="status">{{ busy ? 'Loading products…' : error }}</p>
    <div class="cards">
      @for (p of products; track p.id) {
        <article>
          <small>{{ p.category }}</small>
          <h2>{{ p.productName }}</h2>
          <p>{{ p.description }}</p>
          <strong class="rate">{{ p.annualInterestRate }}% <small>per year</small></strong>
          <p>{{ money(p.minAmount) }} – {{ money(p.maxAmount) }}</p>
          <a [routerLink]="['/products', p.id]">Explore terms →</a>
        </article>
      } @empty {
        @if (!busy && !error) {
          <p>No matching products.</p>
        }
      }
    </div>`,
})
export class Catalogue extends Screen {
  categories = ['Personal Loan', 'Education Loan', 'Home Improvement Loan'];
  products: Product[] = [];
  form = inject(FormBuilder).nonNullable.group({ q: '', category: '' });
  ngOnInit() {
    this.load();
  }
  load() {
    this.run(
      this.api.get<Product[]>('/loan-products?' + new URLSearchParams(this.form.getRawValue())),
      (v) => (this.products = v),
    );
  }
}
@Component({
  imports: [ReactiveFormsModule, RouterLink],
  template: ` <a routerLink="/products">← Catalogue</a>
    @if (p) {
      <div class="split">
        <section>
          <small>{{ p.category }}</small>
          <h1>{{ p.productName }}</h1>
          <p>{{ p.description }}</p>
          <article>
            <strong class="rate">{{ p.annualInterestRate }}%</strong>
            <p>Illustrative annual reducing-balance rate</p>
            <p>
              {{ money(p.minAmount) }} – {{ money(p.maxAmount) }} · {{ p.minTenureMonths }}–{{
                p.maxTenureMonths
              }}
              months
            </p>
          </article>
        </section>
        <section class="formcard">
          <h2>Estimate your EMI</h2>
          <form [formGroup]="form" (ngSubmit)="quote()">
            <label
              ><span>Principal (₹)<i class="required-mark" aria-hidden="true"></i></span
              ><input required type="number" formControlName="amount" /></label
            ><label
              ><span>Tenure (months)<i class="required-mark" aria-hidden="true"></i></span
              ><input required type="number" formControlName="tenure" /></label
            ><button [disabled]="form.invalid || busy">Calculate estimate</button>
          </form>
          @if (emi !== null) {
            <h2>{{ money(emi) }}</h2>
            <p>
              Estimated monthly installment. The final installment includes rounding adjustments.
            </p>
          }
          @if (auth.session()?.role === 'CUSTOMER') {
            <button (click)="apply()" [disabled]="busy || form.invalid">Submit application</button>
          } @else if (!auth.session()) {
            <a routerLink="/login">Sign in to apply →</a>
          }
        </section>
      </div>
    }
    <p role="alert">{{ error }}</p>
    <p role="status">{{ busy ? 'Loading…' : notice }}</p>`,
})
export class ProductDetail extends Screen {
  id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  p?: Product;
  emi: number | null = null;
  form = inject(FormBuilder).nonNullable.group({
    amount: [10000, V.required],
    tenure: [12, V.required],
  });
  ngOnInit() {
    this.run(this.api.get<Product>('/loan-products/' + this.id), (p) => {
      this.p = p;
      this.form.setValue({ amount: p.minAmount, tenure: p.minTenureMonths });
      this.form.controls.amount.addValidators([V.min(p.minAmount), V.max(p.maxAmount)]);
      this.form.controls.tenure.addValidators([V.min(p.minTenureMonths), V.max(p.maxTenureMonths)]);
      this.form.valueChanges.subscribe(() => (this.emi = null));
    });
  }
  quote() {
    const v = this.form.getRawValue();
    this.run(
      this.api.get<{ emi: number }>(
        `/loan-products/${this.id}/quote?amount=${v.amount}&tenure=${v.tenure}`,
      ),
      (v) => (this.emi = v.emi),
    );
  }
  apply() {
    if (confirm('Submit this fictional application for review?'))
      this.run(
        this.api.post<{ id: number }>('/applications', {
          productId: this.id,
          ...this.form.getRawValue(),
        }),
        (r) => this.router.navigate(['/applications', r.id]),
      );
  }
}
