import { expect, test } from '@playwright/test';

import { login } from './support/auth';
import { ensureE2EFixture, FIXTURE_CLASSE } from './support/fixtures';

test.describe('Liste des élèves', () => {
  test('le filtre par classe est disponible', async ({ page }) => {
    await login(page, 'admin', 'admin');
    await ensureE2EFixture(page);

    await page.goto('/eleve');

    const filtre = page.locator('[data-cy="classeFilter"]');
    await expect(filtre).toBeVisible();
    await expect(filtre.locator('option').first()).toContainText('Toutes les classes');
    await expect.poll(() => filtre.locator('option').count(), { timeout: 10_000 }).toBeGreaterThan(1);

    const responsePromise = page.waitForResponse(
      response => response.url().includes('/api/eleves') && response.url().includes('classeId=') && response.request().method() === 'GET',
    );
    await filtre.selectOption({ label: FIXTURE_CLASSE });
    const response = await responsePromise;

    expect(response.ok()).toBeTruthy();
    expect(response.url()).toContain('classeId=');
  });
});
