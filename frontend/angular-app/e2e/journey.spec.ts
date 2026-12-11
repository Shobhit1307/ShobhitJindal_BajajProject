import { test, expect, Page } from '@playwright/test';
import { randomBytes } from 'node:crypto';
import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
const root = resolve('../..');
const env = Object.fromEntries(
  readFileSync(resolve(root, '.env'), 'utf8')
    .trim()
    .split('\n')
    .map((l) => l.split('=')),
);
const evidence = (name: string) => resolve(root, 'documents/screenshots', name + '.png');
async function signIn(p: Page, email: string, password: string) {
  await p.goto('/login');
  await p.getByLabel('Email').fill(email);
  await p.getByLabel('Password').fill(password);
  await p.getByRole('button', { name: 'Sign in', exact: true }).click();
  await expect(p).toHaveURL(/dashboard/);
}
test('customer, officer and admin complete the fictional loan journey', async ({ page: p }) => {
  const password = randomBytes(12).toString('hex'),
    email = 'browser-' + randomBytes(5).toString('hex') + '@example.test';
  p.on('dialog', (d) => d.accept());
  await p.goto('/');
  await expect(p.getByRole('heading', { level: 1 })).toContainText('A clearer path');
  await p.screenshot({ path: evidence('landing'), fullPage: true });
  await p.getByRole('link', { name: 'Get started' }).click();
  await p.getByLabel('Email').fill(email);
  await p.getByLabel('Password').fill(password);
  await expect(p.getByLabel('Email', { exact: true })).toHaveValue(email);
  await p.getByRole('button', { name: 'Register', exact: true }).click();
  await expect(p).toHaveURL(/profile$/);
  await expect(p.getByRole('heading', { name: 'Complete your profile' })).toBeVisible();
  await expect(p.getByRole('button', { name: 'Save profile' })).toBeDisabled();
  await p.goto('/applications');
  await expect(p).toHaveURL(/profile$/);
  await expect(p.getByLabel('Employment type')).toBeEnabled();
  await expect(p.locator('form [required]')).toHaveCount(10);
  await expect(p.getByRole('alert')).toBeEmpty();
  const profile = {
    'First name': 'Mira',
    'Last name': 'Example',
    'Date of birth': '1996-03-12',
    Phone: '9000011111',
    Address: '12 Fictional Street',
    City: 'Demo City',
    State: 'Demo State',
    'Postal code': '400001',
    'Monthly income (₹)': '80000',
  };
  for (const [name, value] of Object.entries(profile))
    await p.getByLabel(name, { exact: true }).fill(value);
  await p.getByLabel('Employment type').selectOption('Full-time');
  await p.getByRole('button', { name: 'Save profile' }).click();
  await expect(p.getByRole('status')).toContainText('Profile saved');
  await p.screenshot({ path: evidence('customer-profile'), fullPage: true });
  await p.reload();
  await expect(p.getByLabel('Employment type')).toHaveValue('Full-time');
  await p.getByRole('link', { name: 'Continue to catalogue' }).click();
  await p.locator('article').filter({ hasText: 'Everyday Personal' }).getByRole('link').click();
  await p.getByLabel('Principal (₹)').fill('30000');
  await p.getByLabel('Tenure (months)').fill('3');
  await p.getByRole('button', { name: 'Calculate estimate' }).click();
  await expect(p.getByText('Estimated monthly installment.', { exact: false })).toBeVisible();
  await p.screenshot({ path: evidence('product-quote') });
  await p.getByRole('button', { name: 'Submit application' }).click();
  await expect(p.getByRole('heading', { name: /Case #/ })).toBeVisible();
  const path = new URL(p.url()).pathname;
  await p.getByRole('button', { name: 'Sign out' }).click();
  await signIn(p, 'officer@example.test', env['OFFICER_PASSWORD']);
  await p.getByRole('link', { name: 'Open applications' }).click();
  await p.screenshot({ path: evidence('officer-queue'), fullPage: true });
  await p.locator('a[href="' + path + '"]').click();
  await p.getByRole('button', { name: 'Start review' }).click();
  await p.getByLabel('Decision remarks').fill('Illustrative terms reviewed.');
  await p.getByRole('button', { name: 'Approve application' }).click();
  await expect(p.locator('.badge')).toHaveText('approved');
  await p.screenshot({ path: evidence('officer-decision') });
  await p.getByRole('button', { name: 'Sign out' }).click();
  await signIn(p, email, password);
  await p.getByRole('link', { name: 'Loans', exact: true }).click();
  await p.getByRole('link', { name: 'View schedule' }).click();
  await p.getByRole('button', { name: /Simulate payment/ }).click();
  await expect(p.getByText('Simulated payment recorded.')).toBeVisible();
  await expect(p.getByRole('cell', { name: 'paid', exact: true })).toBeVisible();
  await p.screenshot({ path: evidence('repayment'), fullPage: true });
  await p.getByRole('button', { name: 'Sign out' }).click();
  await signIn(p, 'admin@example.test', env['ADMIN_PASSWORD']);
  await p.getByRole('link', { name: 'Products', exact: true }).click();
  await expect(p.getByRole('cell', { name: 'Everyday Personal' })).toBeVisible();
  await p.screenshot({ path: evidence('admin-products'), fullPage: true });
});
test('catalogue remains usable on a narrow viewport', async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto('/products');
  await expect(page.getByRole('heading', { name: 'Learning Forward' })).toBeVisible();
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(
    true,
  );
  await page.screenshot({ path: evidence('mobile-catalogue'), fullPage: true });
});

test('Grafana renders its provisioned dashboard against live Prometheus', async ({ page }) => {
  const response = await page.request.post('http://127.0.0.1:3000/login', {
    data: { user: 'admin', password: env['GRAFANA_PASSWORD'] },
  });
  expect(response.ok()).toBeTruthy();
  await page.goto(
    'http://127.0.0.1:3000/d/loanflow/loanflow-operations?orgId=1&from=now-15m&to=now&kiosk',
  );
  await expect(page.getByText('Discovery and service availability', { exact: true })).toBeVisible();
  await expect(page.locator('canvas').first()).toBeVisible({ timeout: 20000 });
  await expect(page.getByText('loan-product-service', { exact: true }).first()).toBeVisible({
    timeout: 20000,
  });
  await page.screenshot({ path: evidence('grafana'), fullPage: true });
});

test('administrator sees current monitoring and other roles cannot access it', async ({
  page,
  request,
}) => {
  const endpoint = '/api/v1/admin/monitoring';
  expect((await request.get(endpoint)).status()).toBe(401);
  const reg = await request.post('/api/v1/auth/register', {
    data: {
      email: 'health-' + randomBytes(5).toString('hex') + '@example.test',
      password: randomBytes(12).toString('hex'),
    },
  });
  expect(reg.status()).toBe(201);
  const customer = await reg.json();
  const login = await request.post('/api/v1/auth/login', {
    data: { email: 'officer@example.test', password: env['OFFICER_PASSWORD'] },
  });
  for (const token of [customer.accessToken, (await login.json()).accessToken]) {
    expect(
      (await request.get(endpoint, { headers: { Authorization: 'Bearer ' + token } })).status(),
    ).toBe(403);
  }
  await signIn(page, 'admin@example.test', env['ADMIN_PASSWORD']);
  await page.getByRole('link', { name: 'Admin profile' }).click();
  await expect(page.getByRole('heading', { name: '7 of 7 targets up' })).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Available', exact: true })).toBeVisible();
  const refresh = page.waitForResponse((r) => r.url().endsWith(endpoint));
  await page.getByRole('button', { name: 'Refresh status' }).click();
  expect((await refresh).status()).toBe(200);
  await expect(page.getByRole('cell', { name: 'UP', exact: true })).toHaveCount(7);
});
