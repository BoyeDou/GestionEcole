import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe('Liste des élèves', () => {
  test('le filtre par classe est disponible', async ({ page }) => {
    await login(page, 'admin', 'admin');

    await page.goto('/eleve');

    const filtre = page.locator('[data-cy="classeFilter"]');
    await expect(filtre).toBeVisible();
    await expect(filtre.locator('option').first()).toContainText('Toutes les classes');
    await expect.poll(() => filtre.locator('option').count(), { timeout: 10_000 }).toBeGreaterThan(1);
  });
});
