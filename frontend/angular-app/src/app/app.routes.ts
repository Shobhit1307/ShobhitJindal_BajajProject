import { AdminProfile } from './monitoring';
import { Routes } from '@angular/router';
import { roleGuard, profileGuard } from './api';
import { Home, Access, Catalogue, ProductDetail } from './public';
import { Dashboard, ProfilePage, Cases, CaseDetail, Loans, LoanDetail } from './workspace';
import { Management, Customers, Officers } from './admin';
const customer = { roles: ['CUSTOMER'] },
  admin = { roles: ['ADMIN'] };
export const routes: Routes = [
  { path: '', component: Home },
  { path: 'login', component: Access },
  { path: 'register', component: Access, data: { register: true } },
  { path: 'products', component: Catalogue },
  { path: 'products/:id', component: ProductDetail },
  { path: 'dashboard', component: Dashboard, canActivate: [roleGuard, profileGuard] },
  { path: 'profile', component: ProfilePage, canActivate: [roleGuard], data: customer },
  { path: 'applications', component: Cases, canActivate: [roleGuard, profileGuard] },
  { path: 'applications/:id', component: CaseDetail, canActivate: [roleGuard, profileGuard] },
  { path: 'loans', component: Loans, canActivate: [roleGuard, profileGuard], data: customer },
  {
    path: 'loans/:id',
    component: LoanDetail,
    canActivate: [roleGuard, profileGuard],
    data: customer,
  },
  { path: 'admin/profile', component: AdminProfile, canActivate: [roleGuard], data: admin },
  { path: 'manage', component: Management, canActivate: [roleGuard], data: admin },
  { path: 'officers', component: Officers, canActivate: [roleGuard], data: admin },
  { path: 'customers', component: Customers, canActivate: [roleGuard], data: admin },
  { path: '**', redirectTo: '' },
];
