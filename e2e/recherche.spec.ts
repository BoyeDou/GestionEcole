import { expect, test } from '@playwright/test';

import { login } from './support/auth';
import { ensureE2EFixture } from './support/fixtures';

test.describe('Recherche globale', () => {
  test("l'administrateur recherche un élève depuis la barre de navigation", async ({ page }) => {
    await login(page, 'admin', 'admin');
    await ensureE2EFixture(page);

    const input = page.locator('[data-cy="globalSearchInput"]');
    await expect(input).toBeVisible();
    await input.fill('Diop');
    await page.locator('[data-cy="globalSearchButton"]').click();

    await expect(page).toHaveURL(/\/recherche\?q=Diop/);
    await expect(page.locator('[data-cy="searchResults"]')).toBeVisible();
    await expect(page.locator('[data-cy="searchResults"]')).toContainText('Diop');
  });
});
