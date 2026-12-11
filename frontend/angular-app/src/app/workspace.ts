import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators as V } from '@angular/forms';
import { catchError, of, throwError } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';
import { Application, History, Installment, Loan, Payment, Profile, Screen } from './api';

@Component({
  imports: [RouterLink],
  template: ` <small>WORKSPACE / {{ auth.session()?.role }}</small>
    <h1>Workspace overview</h1>
    <p>
      {{
        customer
          ? 'Your applications and repayment accounts.'
          : 'Track the flow of applications from submission to activation.'
      }}
    </p>
    <p role="status">{{ busy ? 'Loading overview…' : error }}</p>
    <div class="cards">
      @for (item of cards; track item[0]) {
        <article>
          <small>{{ label(item[0]) }}</small>
          <h2>{{ item[1] }}</h2>
        </article>
      }
    </div>
    <div class="actions">
      <a class="button" routerLink="/applications">Open applications</a>
      @if (customer) {
        <a routerLink="/products">Browse loans →</a><a routerLink="/profile">View profile →</a>
      }
    </div>`,
})
export class Dashboard extends Screen {
  customer = this.auth.session()?.role === 'CUSTOMER';
  cards: [string, number][] = [];
  ngOnInit() {
    if (this.customer)
      this.run(this.api.get<Application[]>('/applications?size=100'), (v) => {
        this.cards = [
          ['latest applications', v.length],
          ['under review', v.filter((x) => x.status === 'UNDER_REVIEW').length],
          ['approved', v.filter((x) => x.status === 'APPROVED').length],
        ];
      });
    else
      this.run(
        this.api.get<Record<string, number>>('/applications/stats'),
        (v) => (this.cards = Object.entries(v)),
      );
  }
}
@Component({
  imports: [ReactiveFormsModule, RouterLink],
  template: ` <small>CUSTOMER / PROFILE</small>
    <h1>{{ existing ? 'Your profile' : 'Complete your profile' }}</h1>
    <p>Use fictional details. Complete all required fields before applying for a loan.</p>
    <form class="formcard" [formGroup]="form" (ngSubmit)="save()">
      <small>* Required fields</small>
      <fieldset disabled [disabled]="!interactive() || !loaded || busy" class="form-fields">
        <div class="formgrid">
          @for (f of fields; track f.key) {
            <label
              ><span>{{ f.label }}<i class="required-mark" aria-hidden="true"></i></span>
              @if (f.key === 'employmentType') {
                <select required formControlName="employmentType">
                  <option value="" disabled>Select employment type</option>
                  @for (option of employmentOptions; track option) {
                    <option [value]="option">{{ option }}</option>
                  }
                </select>
              } @else {
                <input
                  required
                  [type]="f.type"
                  [formControlName]="f.key"
                  [attr.step]="f.key === 'monthlyIncome' ? '0.01' : null"
                />
              }
            </label>
          }
        </div>
        <button [disabled]="form.invalid || busy">Save profile</button>
      </fieldset>
    </form>
    <p role="status">{{ busy ? 'Please wait…' : notice }}</p>
    @if (existing) {
      <a class="button" routerLink="/products">Continue to catalogue →</a>
    }
    @if (!busy && !loaded && error) {
      <button (click)="loadProfile()">Retry loading profile</button>
    }
    <p role="alert">{{ error }}</p>`,
})
export class ProfilePage extends Screen {
  loaded = false;
  existing = false;
  employmentOptions = [
    'Full-time',
    'Part-time',
    'Self-employed',
    'Contract',
    'Student',
    'Retired',
    'Not employed',
    'Other',
  ];
  fields = [
    ['firstName', 'First name', 'text'],
    ['lastName', 'Last name', 'text'],
    ['dateOfBirth', 'Date of birth', 'date'],
    ['phone', 'Phone', 'tel'],
    ['addressLine', 'Address', 'text'],
    ['city', 'City', 'text'],
    ['state', 'State', 'text'],
    ['postalCode', 'Postal code', 'text'],
    ['employmentType', 'Employment type', 'text'],
    ['monthlyIncome', 'Monthly income (₹)', 'number'],
  ].map(([key, label, type]) => ({ key, label, type }));
  form = inject(FormBuilder).nonNullable.group({
    firstName: ['', V.required],
    lastName: ['', V.required],
    dateOfBirth: ['', V.required],
    phone: ['', [V.required, V.pattern(/^\+?\d{10,15}$/)]],
    addressLine: ['', V.required],
    city: ['', V.required],
    state: ['', V.required],
    postalCode: ['', [V.required, V.pattern(/^\d{6}$/)]],
    employmentType: ['', V.required],
    monthlyIncome: [0, [V.required, V.min(0.01)]],
  });
  ngOnInit() {
    this.loadProfile();
  }
  loadProfile() {
    this.run(
      this.api
        .get<Profile>('/customers/me')
        .pipe(
          catchError((e: HttpErrorResponse) => (e.status === 404 ? of(null) : throwError(() => e))),
        ),
      (v) => {
        this.loaded = true;
        this.existing = v !== null;
        if (v) {
          if (!this.employmentOptions.includes(v.employmentType))
            this.employmentOptions.push(v.employmentType);
          this.form.patchValue(v);
        }
      },
    );
  }
  save() {
    if (!this.loaded || this.busy || this.form.invalid) return;
    this.run(this.api.put('/customers/me', this.form.getRawValue()), () => {
      this.existing = true;
      this.notice = 'Profile saved. You can now apply for a loan.';
    });
  }
}
@Component({
  imports: [RouterLink, ReactiveFormsModule],
  template: ` <small>ORIGINATION / CASES</small>
    <h1>Applications</h1>
    <form class="filters" [formGroup]="form" (ngSubmit)="page = 0; load()">
      <label>Search<input formControlName="q" placeholder="Reference or customer" /></label
      ><label
        >Status<select formControlName="status">
          <option value="">All statuses</option>
          @for (s of states; track s) {
            <option [value]="s">{{ label(s) }}</option>
          }
        </select></label
      >
      @if (auth.session()?.role === 'LOAN_OFFICER') {
        <label
          >Assignment<select formControlName="reviewed">
            <option value="false">All cases</option>
            <option value="true">My reviewed cases</option>
          </select></label
        >
      }
      <button>Filter</button>
    </form>
    <p role="status">{{ busy ? 'Loading cases…' : error }}</p>
    <div class="tablebox">
      <table>
        <thead>
          <tr>
            <th>Applicant</th>
            <th>Product</th>
            <th>Amount</th>
            <th>Status</th>
            <th>Case</th>
          </tr>
        </thead>
        <tbody>
          @for (a of rows; track a.id) {
            <tr>
              <td>{{ a.customerName }}</td>
              <td>{{ a.productName }}</td>
              <td>{{ money(a.amount) }}</td>
              <td>
                <span class="badge">{{ label(a.status) }}</span>
              </td>
              <td>
                <a [routerLink]="['/applications', a.id]">View #{{ a.id }}</a>
              </td>
            </tr>
          } @empty {
            <tr>
              <td colspan="5">No applications on this page.</td>
            </tr>
          }
        </tbody>
      </table>
    </div>
    <div class="actions">
      <button [disabled]="page === 0 || busy" (click)="page = page - 1; load()">Previous</button
      ><span>Page {{ page + 1 }}</span
      ><button [disabled]="rows.length < 20 || busy" (click)="page = page + 1; load()">Next</button>
    </div>`,
})
export class Cases extends Screen {
  states = ['SUBMITTED', 'UNDER_REVIEW', 'APPROVED_PENDING_ACTIVATION', 'APPROVED', 'REJECTED'];
  rows: Application[] = [];
  page = 0;
  form = inject(FormBuilder).nonNullable.group({ q: '', status: '', reviewed: 'false' });
  ngOnInit() {
    this.load();
  }
  load() {
    this.run(
      this.api.get<Application[]>(
        '/applications?' +
          new URLSearchParams({ ...this.form.getRawValue(), size: '20', page: String(this.page) }),
      ),
      (v) => (this.rows = v),
    );
  }
}
@Component({
  imports: [ReactiveFormsModule, RouterLink],
  template: ` <a routerLink="/applications">← Applications</a>
    @if (a) {
      <h1>Case #{{ a.id }}</h1>
      <p>{{ a.applicationNumber }}</p>
      <div class="split">
        <article>
          <small>APPLICANT SNAPSHOT</small>
          <h2>{{ a.customerName }}</h2>
          <p>{{ a.productName }} · {{ money(a.amount) }} · {{ a.tenure }} months</p>
          <p>
            {{ a.annualInterestRate }}% annual rate · {{ money(a.monthlyIncome) }} monthly income
          </p>
          <span class="badge">{{ label(a.status) }}</span>
        </article>
        <article>
          <small>DECISION HISTORY</small>
          @for (h of history; track h.id) {
            <p>
              <b>{{ label(h.status) }}</b><br />{{ h.createdAt }} UTC · Actor #{{ h.actorId
              }}<br />{{ h.remarks }}
            </p>
          }
        </article>
      </div>
      @if (auth.session()?.role === 'LOAN_OFFICER') {
        <section class="panel">
          <h2>Review actions</h2>
          @if (a.status === 'SUBMITTED') {
            <button [disabled]="busy" (click)="act('review')">Start review</button>
          } @else if (a.status === 'UNDER_REVIEW') {
            <label
              >Decision remarks<textarea [formControl]="remarks" maxlength="500"></textarea>
            </label>
            <small>Remarks are required for rejection and optional for approval.</small>
            <div class="actions">
              <button [disabled]="busy" (click)="act('approve')">Approve application</button
              ><button
                class="warning"
                [disabled]="busy || !remarks.value.trim()"
                (click)="act('reject')"
              >
                Reject application
              </button>
            </div>
          } @else if (a.status === 'APPROVED_PENDING_ACTIVATION') {
            <button [disabled]="busy" (click)="act('retry')">Retry activation</button>
          } @else {
            <p>Decision recorded.</p>
          }
        </section>
      }
    }
    <p role="alert">{{ error }}</p>
    <p role="status">{{ busy ? 'Loading…' : notice }}</p>`,
})
export class CaseDetail extends Screen {
  id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  a?: Application;
  history: History[] = [];
  remarks = inject(FormBuilder).nonNullable.control('');
  ngOnInit() {
    this.load();
  }
  load() {
    return this.run(
      this.api.get<{ application: Application; history: History[] }>('/applications/' + this.id),
      (v) => {
        this.a = v.application;
        this.history = v.history;
      },
    );
  }
  async act(action: string) {
    if (!confirm('Confirm ' + action + ' for this application?')) return;
    await this.run(
      this.api.post<Application>(`/applications/${this.id}/${action}`, {
        remarks: this.remarks.value,
      }),
      (v) => (this.a = v),
    );
    if (!this.error) await this.load();
  }
}
@Component({
  imports: [RouterLink],
  template: ` <small>SERVICING / ACCOUNTS</small>
    <h1>My loans</h1>
    <p>Review your repayment schedule and simulated payment history.</p>
    <p role="status">{{ busy ? 'Loading…' : error }}</p>
    <div class="cards">
      @for (l of loans; track l.id) {
        <article>
          <small>{{ l.accountNumber }} · {{ l.status }}</small>
          <h2>{{ l.productName }}</h2>
          <strong>{{ money(l.outstanding) }}</strong>
          <p>Outstanding principal</p>
          <a [routerLink]="['/loans', l.id]">View schedule →</a>
        </article>
      } @empty {
        <p>No loan accounts yet.</p>
      }
    </div>`,
})
export class Loans extends Screen {
  loans: Loan[] = [];
  ngOnInit() {
    this.run(this.api.get<Loan[]>('/loans'), (v) => (this.loans = v));
  }
}
@Component({
  imports: [RouterLink],
  template: ` <a routerLink="/loans">← My loans</a>
    @if (data; as d) {
      <h1>{{ d.loan.productName }}</h1>
      <small>{{ d.loan.accountNumber }} · {{ d.loan.status }}</small>
      <div class="cards">
        <article>
          <small>OUTSTANDING PRINCIPAL</small>
          <h2>{{ money(d.loan.outstanding) }}</h2>
        </article>
        <article>
          <small>ORIGINAL PRINCIPAL</small>
          <h2>{{ money(d.loan.principal) }}</h2>
        </article>
      </div>
      <h2>Repayment schedule</h2>
      <div class="tablebox">
        <table>
          <thead>
            <tr>
              <th>No.</th>
              <th>Due date</th>
              <th>Principal</th>
              <th>Interest</th>
              <th>Amount</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            @for (i of d.installments; track i.id) {
              <tr>
                <td>{{ i.number }}</td>
                <td>{{ i.dueDate }}</td>
                <td>{{ money(i.principal) }}</td>
                <td>{{ money(i.interest) }}</td>
                <td>{{ money(i.amount) }}</td>
                <td>{{ label(i.status) }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      @if (next; as n) {
        <button [disabled]="busy" (click)="pay(n)">
          Simulate payment of {{ money(n.amount) }}
        </button>
      }
      <h2>Payment history</h2>
      @for (p of d.payments; track p.id) {
        <article>
          {{ money(p.amount) }} · {{ p.paidAt }} UTC<br /><small>{{ p.reference }}</small>
        </article>
      } @empty {
        <p>No payments recorded.</p>
      }
    }
    <p role="alert">{{ error }}</p>
    <p role="status">{{ busy ? 'Please wait…' : notice }}</p>`,
})
export class LoanDetail extends Screen {
  id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  data?: { loan: Loan; installments: Installment[]; payments: Payment[] };
  key = crypto.randomUUID();
  get next() {
    return this.data?.installments.find((i) => i.status !== 'PAID');
  }
  ngOnInit() {
    this.load();
  }
  load() {
    return this.run(
      this.api.get<NonNullable<typeof this.data>>('/loans/' + this.id),
      (v) => (this.data = v),
    );
  }
  async pay(n: Installment) {
    if (!confirm('Record this simulated full installment? No money will move.')) return;
    await this.run(
      this.api.post('/loans/' + this.id + '/payments', {
        installmentId: n.id,
        amount: n.amount,
        idempotencyKey: this.key,
      }),
      () => (this.key = crypto.randomUUID()),
    );
    if (!this.error) {
      await this.load();
      this.notice = 'Simulated payment recorded.';
      this.cd.markForCheck();
    }
  }
}
