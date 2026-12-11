import { TestBed } from '@angular/core/testing';
import {
  provideRouter,
  Router,
  ActivatedRouteSnapshot,
  RouterStateSnapshot,
} from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { App } from './app';
import { Api, SessionStore, roleGuard, bearer } from './api';
import { Access } from './public';
import { Officers } from './admin';
describe('LoanFlow portal', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([bearer])),
        provideHttpClientTesting(),
      ],
    });
  });
  it('offers a public catalogue and sign-in navigation', () => {
    const f = TestBed.createComponent(App);
    f.detectChanges();
    expect(f.nativeElement.textContent).toContain('Catalogue');
    expect(f.nativeElement.textContent).toContain('Sign in');
  });
  it('validates registration email and password', () => {
    const p = TestBed.createComponent(Access).componentInstance;
    p.form.setValue({ email: 'incorrect', password: 'short' });
    expect(p.form.invalid).toBe(true);
    p.form.setValue({ email: 'demo@example.test', password: 'fictional-password' });
    expect(p.form.valid).toBe(true);
  });
  it('requires matching passwords and submits only the officer email and password', async () => {
    const page = TestBed.createComponent(Officers).componentInstance;
    const http = TestBed.inject(HttpTestingController);
    page.form.setValue({
      email: 'hire@example.test',
      password: 'fictional-example',
      confirmation: 'mismatch',
    });
    page.create();
    http.expectNone('/api/v1/auth/officers');
    page.form.controls.confirmation.setValue('fictional-example');
    page.create();
    const request = http.expectOne('/api/v1/auth/officers');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      email: 'hire@example.test',
      password: 'fictional-example',
    });
    request.flush({ id: 7, email: 'hire@example.test', role: 'LOAN_OFFICER' });
    await Promise.resolve();
    expect(page.form.controls.password.value).toBe('');
    expect(page.notice).toContain('hire@example.test');
  });
  it('restricts an admin route and clears the tab session on logout', () => {
    const auth = TestBed.inject(SessionStore);
    auth.save({ role: 'CUSTOMER', accessToken: 'test-only', expiresIn: 60 });
    const result = TestBed.runInInjectionContext(() =>
      roleGuard(
        { data: { roles: ['ADMIN'] } } as unknown as ActivatedRouteSnapshot,
        {} as RouterStateSnapshot,
      ),
    );
    expect(TestBed.inject(Router).serializeUrl(result as ReturnType<Router['createUrlTree']>)).toBe(
      '/dashboard',
    );
    auth.clear();
    expect(sessionStorage.getItem('loanflow')).toBeNull();
  });
  it('attaches the session bearer to API requests', () => {
    TestBed.inject(SessionStore).save({
      role: 'CUSTOMER',
      accessToken: 'test-only',
      expiresIn: 60,
    });
    TestBed.inject(Api).get('/loans').subscribe();
    const req = TestBed.inject(HttpTestingController).expectOne('/api/v1/loans');
    expect(req.request.headers.get('Authorization')).toBe('Bearer test-only');
    req.flush([]);
  });
});
