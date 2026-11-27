import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe('Annonces', () => {
  test("l'administrateur publie une annonce sur le tableau d'affichage", async ({ page }) => {
    await login(page, 'admin', 'admin');
    await page.goto('/annonces');

    await expect(page.getByRole('heading', { name: 'Annonces' })).toBeVisible();

    const titre = `Annonce E2E ${Date.now()}`;
    await page.locator('[data-cy="newAnnonce"]').click();
    await page.locator('[data-cy="annonceTitre"]').fill(titre);
    await page.locator('[data-cy="annonceContenu"]').fill('Contenu de démonstration publié par le test E2E.');
    await page.locator('[data-cy="annoncePublier"]').click();

    await expect(page.locator('[data-cy="annoncesList"]')).toContainText(titre);
  });
});
