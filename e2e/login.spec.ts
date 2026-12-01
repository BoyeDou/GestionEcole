import { expect, test } from '@playwright/test';

import { authenticationToken, login } from './support/auth';

test.describe('Authentification', () => {
  test('un administrateur se connecte et accede a la plateforme', async ({ page }) => {
    await login(page, 'admin', 'admin');

    await expect(page).not.toHaveURL(/\/login/);
    await expect(page.locator('body')).toContainText('Dou School');
  });

  test('un compte avec mot de passe initial le change puis se reconnecte', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const token = await authenticationToken(page);

    const loginName = `e2e_forced_${Date.now()}`;
    const createResponse = await page.request.post('/api/admin/users', {
      headers: { Authorization: `Bearer ${token}` },
      data: {
        login: loginName,
        email: `${loginName}@example.com`,
        firstName: 'E2E',
        lastName: 'Forced',
        langKey: 'fr',
        activated: true,
        authorities: ['ROLE_USER'],
      },
    });
    expect(createResponse.ok()).toBeTruthy();

    await page.evaluate(() => {
      localStorage.clear();
      sessionStorage.clear();
    });
    await login(page, loginName, 'Passer123');

    await expect(page).toHaveURL(/\/account\/password/);
    await expect(page.locator('[data-cy="passwordChangeRequired"]')).toBeVisible();

    const nouveauMotDePasse = 'NouveauPasser123!';
    await page.locator('[data-cy="currentPassword"]').fill('Passer123');
    await page.locator('[data-cy="newPassword"]').fill(nouveauMotDePasse);
    await page.locator('[data-cy="confirmPassword"]').fill(nouveauMotDePasse);
    await page.locator('[data-cy="recoveryEmail"]').fill(`${loginName}@example.com`);
    await page.locator('[data-cy="submit"]').click();

    await expect(page).not.toHaveURL(/\/account\/password/);
    await expect(page.locator('body')).toContainText('Dou School');

    await page.evaluate(() => {
      localStorage.clear();
      sessionStorage.clear();
    });
    await login(page, loginName, nouveauMotDePasse);
    await expect(page).not.toHaveURL(/\/account\/password/);

    const suppression = await page.request.delete(`/api/admin/users/${loginName}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    expect(suppression.ok()).toBeTruthy();
  });
});
