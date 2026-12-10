import { defineConfig } from '@playwright/test';
export default defineConfig({
  testDir: './e2e',
  timeout: 120000,
  workers: 1,
  reporter: 'list',
  outputDir: '../../.local/browser-results',
  use: {
    baseURL: 'http://127.0.0.1:4200',
    channel: process.env['CHROME_CHANNEL'] || 'chrome',
    viewport: { width: 1280, height: 900 },
    screenshot: 'off',
    trace: 'off',
  },
});
