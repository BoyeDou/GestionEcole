import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe('Messagerie', () => {
  test("l'administrateur envoie un message interne", async ({ page }) => {
    await login(page, 'admin', 'admin');
    await page.goto('/messagerie');

    await expect(page.getByRole('heading', { name: 'Messagerie' })).toBeVisible();

    await page.locator('[data-cy="recipientSearch"]').fill('professeur');
    const recipient = page.locator('[data-cy="recipientList"] button', { hasText: 'professeur' }).first();
    await expect(recipient).toBeVisible();
    await recipient.click();

    const texte = `Message E2E ${Date.now()}`;
    await page.locator('[data-cy="messageInput"]').fill(texte);
    await page.locator('[data-cy="sendMessage"]').click();

    await expect(page.locator('[data-cy="messageThread"]')).toContainText(texte);
  });
});
