import {
  Injectable,
  inject,
  signal,
  ChangeDetectorRef,
  Directive,
  afterNextRender,
} from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { firstValueFrom, Observable, map, catchError, of } from 'rxjs';

type Role = 'CUSTOMER' | 'LOAN_OFFICER' | 'ADMIN';
interface Session {
  accessToken: string;
  role: Role;
  expiresIn: number;
}
@Injectable({ providedIn: 'root' })
export class SessionStore {
  private restore(): Session | null {
    try {
      const raw = sessionStorage.getItem('loanflow');
      if (!raw) return null;
      const s = JSON.parse(raw);
      if (s.until > Date.now()) return s;
    } catch {}
    return null;
  }
  session = signal<Session | null>(this.restore());
  save(s: Session) {
    sessionStorage.setItem(
      'loanflow',
      JSON.stringify({ ...s, until: Date.now() + s.expiresIn * 1000 }),
    );
    this.session.set(s);
  }
  clear() {
    sessionStorage.removeItem('loanflow');
    this.session.set(null);
  }
}
const base = () =>
  document.querySelector<HTMLMetaElement>('meta[name="loanflow-api"]')?.content || '/api/v1';
export const bearer: HttpInterceptorFn = (request, next) => {
  const s = inject(SessionStore).session();
  return next(
    s && request.url.startsWith(base() + '/')
      ? request.clone({ setHeaders: { Authorization: 'Bearer ' + s.accessToken } })
      : request,
  );
};
export const roleGuard: CanActivateFn = (route) => {
  const s = inject(SessionStore).session();
  const router = inject(Router);
  return s && (!route.data['roles'] || route.data['roles'].includes(s.role))
    ? true
    : router.createUrlTree([s ? '/dashboard' : '/login']);
};
@Injectable({ providedIn: 'root' })
export class Api {
  private http = inject(HttpClient);
  get<T>(path: string) {
    return this.http.get<T>(base() + path);
  }
  post<T>(path: string, body: unknown) {
    return this.http.post<T>(base() + path, body);
  }
  put<T>(path: string, body: unknown) {
    return this.http.put<T>(base() + path, body);
  }
  delete(path: string) {
    return this.http.delete(base() + path);
  }
}
// The customer service is authoritative across reloads and other tabs.
export const profileGuard: CanActivateFn = () => {
  const session = inject(SessionStore).session();
  if (session?.role !== 'CUSTOMER') return true;
  const router = inject(Router);
  return inject(Api)
    .get<Profile>('/customers/me')
    .pipe(
      map(() => true),
      catchError((err: HttpErrorResponse) =>
        of(router.createUrlTree([err.status === 401 ? '/login' : '/profile'])),
      ),
    );
};
export interface Product {
  id: number;
  productCode: string;
  productName: string;
  category: string;
  description: string;
  annualInterestRate: number;
  minAmount: number;
  maxAmount: number;
  minTenureMonths: number;
  maxTenureMonths: number;
  active: boolean;
  reserved: boolean;
}
export interface Profile {
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  phone: string;
  addressLine: string;
  city: string;
  state: string;
  postalCode: string;
  employmentType: string;
  monthlyIncome: number;
}
export interface Application {
  id: number;
  applicationNumber: string;
  customerName: string;
  productName: string;
  amount: number;
  annualInterestRate: number;
  tenure: number;
  monthlyIncome: number;
  status: string;
  remarks: string;
  createdAt: string;
  accountId: number | null;
}
export interface History {
  id: number;
  status: string;
  actorId: number;
  remarks: string;
  createdAt: string;
}
export interface Loan {
  id: number;
  accountNumber: string;
  productName: string;
  principal: number;
  outstanding: number;
  emi: number;
  status: string;
}
export interface Installment {
  id: number;
  number: number;
  dueDate: string;
  principal: number;
  interest: number;
  amount: number;
  status: string;
}
export interface Payment {
  id: number;
  reference: string;
  amount: number;
  paidAt: string;
}
export type { Session };
@Directive({ host: { '[attr.inert]': 'interactive() ? null : ""' } })
export abstract class Screen {
  // A newly mounted form becomes interactive after its value accessors have been attached.
  readonly interactive = signal(false);
  constructor() {
    afterNextRender(() => this.interactive.set(true));
  }
  api = inject(Api);
  auth = inject(SessionStore);
  router = inject(Router);
  cd = inject(ChangeDetectorRef);
  busy = false;
  error = '';
  notice = '';
  async run<T>(source: Observable<T>, success: (value: T) => void) {
    this.busy = true;
    this.error = '';
    this.notice = '';
    try {
      success(await firstValueFrom(source));
    } catch (e) {
      const ex = e as HttpErrorResponse;
      this.error =
        ex.error?.detail ||
        (ex.status === 401
          ? 'Your credentials or session are invalid. Sign in again.'
          : ex.status === 403
            ? 'Your role cannot perform this action.'
            : 'Request failed. Check the service and try again.');
      if (ex.error?.fields)
        this.error +=
          ' ' +
          Object.entries(ex.error.fields)
            .map(([key, v]) => key + ' ' + v)
            .join(', ');
    } finally {
      this.busy = false;
      this.cd.markForCheck();
    }
  }
  money(n: number) {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 2,
    }).format(n);
  }
  label(s: string) {
    return s.toLowerCase().replaceAll('_', ' ');
  }
}
