import { defineConfig } from '@playwright/test';

const port = process.env.PLAYWRIGHT_PORT || '8001';
const baseURL = process.env.PLAYWRIGHT_BASE_URL || `http://localhost:${port}`;
const pnpmCommand = process.env.npm_execpath
  ? `${process.execPath} ${process.env.npm_execpath}`
  : 'pnpm';
const nodeMajorVersion = Number(process.versions.node.split('.')[0]);
const nodeOptions =
  nodeMajorVersion >= 17 ? 'NODE_OPTIONS=--openssl-legacy-provider ' : '';

export default defineConfig({
  testDir: './tests/e2e',
  timeout: 120 * 1000,
  expect: { timeout: 10 * 1000 },
  retries: 0,
  maxFailures: 1,
  fullyParallel: true,
  workers: 2,
  reporter: [
    ['html', { outputFolder: 'playwright-report' }],
    ['json', { outputFile: 'test-results/results.json' }],
    ['list'],
  ],
  use: {
    baseURL,
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    video: 'off',
    viewport: { width: 375, height: 667 },
    userAgent:
      'Mozilla/5.0 (iPhone; CPU iPhone OS 14_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/14.0 Mobile/15E148 Safari/604.1',
    ...(process.env.PLAYWRIGHT_CHROME_EXECUTABLE_PATH
      ? {
          launchOptions: {
            executablePath: process.env.PLAYWRIGHT_CHROME_EXECUTABLE_PATH,
          },
        }
      : {}),
  },
  projects: [{ name: 'Mobile (375px)' }],
  webServer: {
    command: `${nodeOptions}PORT=${port} ${pnpmCommand} start`,
    url: baseURL,
    reuseExistingServer: !process.env.CI,
    timeout: 120 * 1000,
    stdout: 'pipe',
    stderr: 'pipe',
  },
});
