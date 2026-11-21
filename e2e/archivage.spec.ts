import { expect, test } from '@playwright/test';

import { authenticationToken, login } from './support/auth';

test.describe('Archivage', () => {
  test('une matiere est archivee depuis la liste sans suppression physique', async ({ page }) => {
    await login(page, 'admin', 'admin');
    const token = await authenticationToken(page);

    const nommatiere = `E2E_ARCHIVE_${Date.now()}`;
    const createResponse = await page.request.post('/api/matieres', {
      headers: { Authorization: `Bearer ${token}` },
      data: { nommatiere, coefficient: 1 },
    });
    expect(createResponse.ok()).toBeTruthy();
    const created = (await createResponse.json()) as { id: number };
    expect(created.id).toBeTruthy();

    await page.goto('/matiere');
    const row = page.locator('tr', { hasText: nommatiere });
    await expect(row).toBeVisible();

    await row.getByRole('button', { name: /Archiver/ }).click();
    await page.locator('.modal-content').getByRole('button', { name: /Archiver/ }).click();

    await expect(page.locator('tr', { hasText: nommatiere })).toHaveCount(0);

    const listResponse = await page.request.get('/api/matieres', { headers: { Authorization: `Bearer ${token}` } });
    expect(listResponse.ok()).toBeTruthy();
    const matieres = (await listResponse.json()) as Array<{ id: number }>;
    expect(matieres.some(matiere => matiere.id === created.id)).toBe(false);
  });
});
