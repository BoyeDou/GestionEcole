import { expect, test } from '@playwright/test';

import { login } from './support/auth';
import { ensureE2EFixture } from './support/fixtures';
import { signer } from './support/verification';

test.describe('Vérification QR', () => {
  test('un bulletin signé est reconnu publiquement', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const fixture = await ensureE2EFixture(page);

    await page.goto(`/verifier/${signer(`BULLETIN|${fixture.eleve.id}|1|12.5`)}`);

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document authentique');
    await expect(page.locator('[data-cy="verificationName"]')).toContainText(fixture.eleve.prenom);
    await expect(page.locator('[data-cy="verificationAverage"]')).toContainText(/12[.,]5/);
  });

  test('un jeton invalide est refusé', async ({ page }) => {
    await page.goto('/verifier/invalide.invalide');

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document non reconnu');
  });
});
