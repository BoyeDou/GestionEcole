import { expect, test } from '@playwright/test';

import { authenticationToken, login } from './support/auth';
import { signer } from './support/verification';

test.describe('Vérification QR', () => {
  test('un bulletin signé est reconnu publiquement', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const jwt = await authenticationToken(page);
    const response = await page.request.get('/api/eleves?size=1', { headers: { Authorization: `Bearer ${jwt}` } });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const eleve = Array.isArray(body) ? body[0] : body.content?.[0];
    test.skip(!eleve, 'Aucun élève disponible pour le test.');

    await page.goto(`/verifier/${signer(`BULLETIN|${eleve.id}|1|12.5`)}`);

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document authentique');
    await expect(page.locator('[data-cy="verificationName"]')).toContainText(eleve.prenom);
    await expect(page.locator('[data-cy="verificationAverage"]')).toContainText(/12[.,]5/);
  });

  test('un jeton invalide est refusé', async ({ page }) => {
    await page.goto('/verifier/invalide.invalide');

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document non reconnu');
  });
});
