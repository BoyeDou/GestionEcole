import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe('Multi-écoles', () => {
  test("le super-admin voit l'établissement courant et le sélecteur", async ({ page }) => {
    await login(page, 'admin', 'admin');

    await expect(page.locator('[data-cy="currentEtablissement"]')).toContainText('Dou School');
    await expect(page.locator('[data-cy="etablissementSelector"]')).toBeVisible();

    await page.locator('[data-cy="etablissementSelector"]').click();
    await expect.poll(() => page.locator('[data-cy="etablissementOption"]').count()).toBeGreaterThan(0);
  });
});
