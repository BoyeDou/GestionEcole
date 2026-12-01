import { expect, test } from '@playwright/test';

import { authenticationToken, login } from './support/auth';
import { ensureE2EFixture } from './support/fixtures';
import { signer } from './support/verification';

test.describe('Reçus de paiement', () => {
  test('un reçu est téléchargeable en PDF et vérifiable publiquement', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const fixture = await ensureE2EFixture(page);
    const jwt = await authenticationToken(page);
    const paiement = fixture.paiementActif;

    const response = await page.request.get(`/api/paiements/${paiement.id}/recu`, {
      headers: { Authorization: `Bearer ${jwt}` },
    });
    expect(response.status()).toBe(200);
    expect(response.headers()['content-type']).toContain('application/pdf');
    const contenu = await response.body();
    expect(contenu.subarray(0, 4).toString('latin1')).toBe('%PDF');
    expect(contenu.length).toBeGreaterThan(1000);

    await page.goto(`/verifier/${signer(`RECU|${paiement.id}`)}`);

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document authentique');
    await expect(page.locator('[data-cy="verificationType"]')).toContainText('Reçu');
    await expect(page.locator('[data-cy="verificationName"]')).toContainText(fixture.eleve.prenom);

    const entier = Math.trunc(paiement.montant).toString();
    const montantFormate = new RegExp(entier.replace(/\B(?=(\d{3})+(?!\d))/g, '[\\s\\u00A0\\u202F]'));
    await expect(page.locator('[data-cy="verificationAmount"]')).toContainText(montantFormate);
  });

  test('un reçu annulé est signalé comme annulé', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const fixture = await ensureE2EFixture(page);
    const paiement = fixture.paiementAnnule;

    await page.goto(`/verifier/${signer(`RECU|${paiement.id}`)}`);

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document authentique, mais annulé');
    await expect(page.locator('[data-cy="verificationType"]')).toContainText('Reçu');
    await expect(page.locator('[data-cy="verificationName"]')).toContainText(fixture.eleve.prenom);
  });
});
