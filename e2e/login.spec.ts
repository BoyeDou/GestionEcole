import { expect, test } from '@playwright/test';

import { authenticationToken, login } from './support/auth';

test.describe('Authentification', () => {
  test('un administrateur se connecte et accede a la plateforme', async ({ page }) => {
    await login(page, 'admin', 'admin');

    await expect(page).not.toHaveURL(/\/login/);
    await expect(page.locator('body')).toContainText('Dou School');
  });

  test('un compte avec mot de passe initial est force de le changer', async ({ page }) => {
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
    await expect(page.locator('body')).toContainText('Mot de passe');

    await page.request.delete(`/api/admin/users/${loginName}`, { headers: { Authorization: `Bearer ${token}` } });
  });
});
