import { expect, test } from '@playwright/test';

import { authenticationToken, login } from './support/auth';
import { signer } from './support/verification';

test.describe('Bulletins de notes', () => {
  test('un bulletin est téléchargeable en PDF et vérifiable publiquement', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const jwt = await authenticationToken(page);
    const headers = { Authorization: `Bearer ${jwt}` };

    const elevesResponse = await page.request.get('/api/eleves?page=0&size=1', { headers });
    expect(elevesResponse.ok()).toBeTruthy();
    const elevesBody = await elevesResponse.json();
    const eleve = Array.isArray(elevesBody) ? elevesBody[0] : elevesBody.content?.[0];
    test.skip(!eleve, 'Aucun élève disponible pour le test.');

    const response = await page.request.get(`/api/bulletins/pdf?eleveId=${eleve.id}&semestre=1`, { headers });
    expect(response.status()).toBe(200);
    expect(response.headers()['content-type']).toContain('application/pdf');
    const contenu = await response.body();
    expect(contenu.subarray(0, 4).toString('latin1')).toBe('%PDF');
    expect(contenu.length).toBeGreaterThan(1000);

    await page.goto(`/verifier/${signer(`BULLETIN|${eleve.id}|1|12.5`)}`);

    await expect(page.locator('[data-cy="verificationStatus"]')).toContainText('Document authentique');
    await expect(page.locator('[data-cy="verificationType"]')).toContainText('Bulletin de notes');
    await expect(page.locator('[data-cy="verificationName"]')).toContainText(eleve.prenom);
    await expect(page.locator('[data-cy="verificationAverage"]')).toContainText(/12[.,]5/);
  });
});
