import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe('Administration des établissements', () => {
  test('le super-admin crée, renomme puis désactive une école', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const code = `E2E${Date.now().toString().slice(-6)}`;

    await page.locator('#admin-menu').click();
    await page.locator('[data-cy="etablissementsMenu"]').click();
    await expect(page).toHaveURL(/\/admin\/etablissements/);
    await expect(page.locator('h1')).toContainText('Établissements');

    // Création
    await page.locator('[data-cy="nouvelleEcole"]').click();
    await page.locator('[data-cy="etablissementCode"]').fill(code.toLowerCase());
    await page.locator('[data-cy="etablissementNom"]').fill('École E2E');
    await page.locator('[data-cy="etablissementEmail"]').fill(`${code.toLowerCase()}@example.com`);
    await page.locator('[data-cy="enregistrerEcole"]').click();
    await expect(page.locator('[data-cy="etablissementsSucces"]')).toContainText('créé');

    const ligne = page.locator('[data-cy="etablissementRow"]', { hasText: code });
    await expect(ligne).toContainText('École E2E');
    await expect(ligne).toContainText(code);

    // Le sélecteur de la navbar propose la nouvelle école active
    await page.locator('[data-cy="etablissementSelector"]').click();
    await expect(page.locator('[data-cy="etablissementOption"]', { hasText: 'École E2E' })).toBeVisible();
    await page.locator('h1').click();

    // Renommage
    await ligne.locator('[data-cy="modifierEcole"]').click();
    await page.locator('[data-cy="etablissementNom"]').fill('École E2E renommée');
    await page.locator('[data-cy="enregistrerEcole"]').click();
    await expect(page.locator('[data-cy="etablissementsSucces"]')).toContainText('mis à jour');
    await expect(page.locator('[data-cy="etablissementRow"]', { hasText: code })).toContainText('École E2E renommée');

    // Désactivation logique (aucune suppression)
    await page.locator('[data-cy="etablissementRow"]', { hasText: code }).locator('[data-cy="basculerEcole"]').click();
    await expect(page.locator('[data-cy="etablissementsSucces"]')).toContainText('désactivé');
    await expect(page.locator('[data-cy="etablissementRow"]', { hasText: code })).toContainText('Inactive');

    // L'école désactivée n'est plus proposée dans le sélecteur
    await page.locator('[data-cy="etablissementSelector"]').click();
    await expect(page.locator('[data-cy="etablissementOption"]', { hasText: 'Dou School' })).toBeVisible();
    await expect(page.locator('[data-cy="etablissementOption"]', { hasText: 'École E2E renommée' })).toHaveCount(0);
  });
});
