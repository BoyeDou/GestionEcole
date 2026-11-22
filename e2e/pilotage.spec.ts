import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe('Pilotage', () => {
  test("l'administrateur consulte le tableau de bord", async ({ page }) => {
    await login(page, 'admin', 'admin');

    await page.goto('/pilotage');

    await expect(page.getByRole('heading', { name: 'Tableau de bord' })).toBeVisible();
    await expect(page.locator('[data-cy="kpiEffectif"]')).toBeVisible();
    await expect(page.locator('[data-cy="kpiRecettes"]')).toBeVisible();
    await expect(page.locator('[data-cy="kpiImpayes"]')).toBeVisible();
    await expect(page.getByRole('heading', { name: 'Recettes des 6 derniers mois' })).toBeVisible();
    await expect(page.getByRole('heading', { name: 'Absences par classe' })).toBeVisible();
  });
});
