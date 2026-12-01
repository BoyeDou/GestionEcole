import { expect, test, type Page } from '@playwright/test';

import { authenticationToken, login } from './support/auth';
import { signer } from './support/verification';

interface PaiementE2E {
  id: number;
  montant: number;
  annule: boolean;
  eleve?: { prenom?: string; nom?: string } | null;
}

async function paiements(page: Page, jwt: string): Promise<PaiementE2E[]> {
  const response = await page.request.get('/api/paiements', { headers: { Authorization: `Bearer ${jwt}` } });
  expect(response.ok()).toBeTruthy();
  return (await response.json()) as PaiementE2E[];
}

test.describe('Reçus de paiement', () => {
  test('un reçu est téléchargeable en PDF et vérifiable publiquement', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const jwt = await authenticationToken(page);
    const liste = await paiements(page, jwt);
    const paiement = liste.find(item => !item.annule && item.eleve && typeof item.montant === 'number');
    test.skip(!paiement, 'Aucun paiement actif disponible pour le test.');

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
    await expect(page.locator('[data-cy="verificationName"]')).toContainText(paiement.eleve!.prenom!);

    const entier = Math.trunc(paiement.montant).toString();
    const montantFormate = new RegExp(entier.replace(/\B(?=(\d{3})+(?!\d))/g, '[\\s\\u00A0\\u202F]'));
    await expect(page.locator('[data-cy="verificationAmount"]')).toContainText(montantFormate);
  });

  test('un reçu annulé est signalé comme annulé', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const jwt = await authenticationToken(page);
    const liste = await paiements(page, jwt);
    const paiement = liste.find(item => item.annule && item.eleve);
    test.skip(!paiement, 'Aucun paiement annulé disponible pour le test.');

    await page.goto(`/verifier/${signer(`RECU|${paiement.id}`)}`);

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document authentique, mais annulé');
    await expect(page.locator('[data-cy="verificationType"]')).toContainText('Reçu');
    await expect(page.locator('[data-cy="verificationName"]')).toContainText(paiement.eleve!.prenom!);
  });
});
