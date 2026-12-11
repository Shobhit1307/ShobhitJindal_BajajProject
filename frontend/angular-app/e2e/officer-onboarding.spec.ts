import { expect, test } from '@playwright/test';
import { randomBytes } from 'node:crypto';
import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';

test('admin hires an officer who signs in and records both decisions', async ({
  page,
  request,
}) => {
  const base = '/api/v1';
  const id = randomBytes(6).toString('hex');
  const officer = {
    email: 'reviewer-' + id + '@example.test',
    password: randomBytes(16).toString('hex'),
  };
  const customer = {
    email: 'applicant-' + id + '@example.test',
    password: randomBytes(16).toString('hex'),
  };
  const adminPassword = readFileSync(resolve('../../.env'), 'utf8')
    .match(/^ADMIN_PASSWORD=(.+)$/m)![1]
    .trim();
  const post = (path: string, data: object, token?: string) =>
    request.post(base + path, {
      data,
      headers: token ? { Authorization: 'Bearer ' + token } : {},
    });
  const login = async (email: string, password: string) => {
    await page.goto('/login');
    await page.getByLabel('Email', { exact: true }).fill(email);
    await page.getByLabel('Password', { exact: true }).fill(password);
    await page.getByRole('button', { name: 'Sign in', exact: true }).click();
    await expect(page).toHaveURL(/dashboard$/);
  };
  // Use dedicated cases so manual testers keep their prepared queue.
  expect((await post('/auth/register', customer)).status()).toBe(201);
  const { accessToken } = await (await post('/auth/login', customer)).json();
  const headers = { Authorization: 'Bearer ' + accessToken };
  expect((await post('/auth/officers', officer)).status()).toBe(401);
  expect((await post('/auth/officers', officer, accessToken)).status()).toBe(403);
  expect(
    (
      await request.put(base + '/customers/me', {
        headers,
        data: {
          firstName: 'Case',
          lastName: 'Reviewer',
          dateOfBirth: '1996-03-12',
          phone: '9000011111',
          addressLine: '12 Example Lane',
          city: 'Pune',
          state: 'Maharashtra',
          postalCode: '411001',
          employmentType: 'Salaried',
          monthlyIncome: 80000,
        },
      })
    ).status(),
  ).toBe(200);
  const [product] = await (await request.get(base + '/loan-products?q=Everyday')).json();
  const cases: number[] = [];
  for (const amount of [30000, 33000]) {
    const result = await post(
      '/applications',
      { productId: product.id, amount, tenure: 3 },
      accessToken,
    );
    expect(result.status()).toBe(201);
    cases.push((await result.json()).id);
  }

  await login('admin@example.test', adminPassword);
  await page.getByRole('link', { name: 'Officers' }).click();
  await page.getByLabel('Officer email').fill(officer.email);
  await page.getByLabel('Password', { exact: true }).fill(officer.password);
  await page.getByLabel('Confirm password').fill('different-password');
  const create = page.getByRole('button', { name: 'Create officer' });
  await expect(create).toBeDisabled();
  await page.getByLabel('Confirm password').fill(officer.password);
  await expect(page.getByLabel('Officer email')).toHaveValue(officer.email);
  await expect(create).toBeEnabled();
  const created = page.waitForResponse(
    (r) => r.url().endsWith('/auth/officers') && r.request().method() === 'POST',
  );
  await create.click();
  const response = await created;
  expect(response.status()).toBe(201);
  const account = await response.json();
  expect(account).toEqual({ id: expect.any(Number), email: officer.email, role: 'LOAN_OFFICER' });
  await expect(page.getByRole('status')).toContainText(officer.email);
  await expect(page.getByLabel('Password', { exact: true })).toHaveValue('');
  await page.screenshot({ path: resolve('../../documents/screenshots/admin-add-officer.png') });
  const adminToken = (
    await (
      await post('/auth/login', { email: 'admin@example.test', password: adminPassword })
    ).json()
  ).accessToken;
  expect((await post('/auth/officers', customer, adminToken)).status()).toBe(409);
  expect((await post('/auth/officers', { ...officer, role: 'ADMIN' }, adminToken)).status()).toBe(
    400,
  );

  await page.getByRole('button', { name: 'Sign out' }).click();
  await login(officer.email, officer.password);
  const officerToken = (await (await post('/auth/login', officer)).json()).accessToken;
  expect((await post('/auth/officers', officer, officerToken)).status()).toBe(403);
  await expect(page.getByRole('link', { name: 'Officers' })).toHaveCount(0);
  page.on('dialog', (d) => d.accept());
  for (const [index, action] of ['Approve', 'Reject'].entries()) {
    await page.goto('/applications/' + cases[index]);
    await page.getByRole('button', { name: 'Start review' }).click();
    await page.getByLabel('Decision remarks').fill('Fictional review by the newly hired officer.');
    await page.getByRole('button', { name: action + ' application' }).click();
    const status = index === 0 ? 'approved' : 'rejected';
    await expect(page.locator('.badge')).toHaveText(status);
    const detail = await (
      await request.get(base + '/applications/' + cases[index], { headers })
    ).json();
    expect(detail.history.at(-1)).toMatchObject({
      status: status.toUpperCase(),
      actorId: account.id,
    });
    expect(detail.application.reviewerId).toBe(account.id);
  }
});
