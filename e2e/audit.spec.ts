import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe("Journal d'audit", () => {
  test("l'administrateur consulte les evenements d'audit", async ({ page }) => {
    await login(page, 'admin', 'admin');

    await page.goto('/audit');

    await expect(page.getByRole('heading', { name: "Journal d'audit" })).toBeVisible();
    await expect(page.locator('table')).toBeVisible();
  });
});
