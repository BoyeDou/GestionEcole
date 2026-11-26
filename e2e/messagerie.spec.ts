import { expect, test } from '@playwright/test';

import { login } from './support/auth';

test.describe('Messagerie', () => {
  test("l'administrateur envoie un message interne et ne voit que le nom du destinataire", async ({ page }) => {
    await login(page, 'admin', 'admin');
    await page.goto('/messagerie');

    await expect(page.getByRole('heading', { name: 'Messagerie' })).toBeVisible();

    await page.locator('[data-cy="recipientSearch"]').fill('Awa Diop');
    const destinataire = page.locator('[data-cy="recipientList"] .list-group-item', { hasText: 'Awa Diop' }).first();
    await expect(destinataire).toBeVisible();
    // Seul le nom et le role sont affiches : ni login, ni matricule, ni telephone.
    await expect(destinataire).not.toContainText('professeur');
    await expect(destinataire.locator('[data-cy="recipientRole"]')).toHaveText(
      /Administrateur|Direction|Enseignant|Élève|Parent|Utilisateur/,
    );
    // Le nom n'est pas tronque par les actions compactes.
    const nom = destinataire.locator('[data-cy="recipientName"]');
    await expect(nom).toHaveText('Awa Diop');
    expect(await nom.evaluate(element => element.scrollWidth <= element.clientWidth + 1)).toBe(true);
    await destinataire.locator('[data-cy="startConversation"]').click();
    await expect(page.locator('[data-cy="threadTitle"]')).toContainText('Awa Diop');

    const texte = `Message E2E ${Date.now()}`;
    await page.locator('[data-cy="messageInput"]').fill(texte);
    await page.locator('[data-cy="sendMessage"]').click();

    await expect(page.locator('[data-cy="messageThread"]')).toContainText(texte);
  });

  test('les messages arrivent en temps réel sans rechargement', async ({ browser }) => {
    const contexteA = await browser.newContext();
    const contexteB = await browser.newContext();
    const pageA = await contexteA.newPage();
    const pageB = await contexteB.newPage();
    try {
      await login(pageA, 'admin', 'admin');
      await login(pageB, 'admin', 'admin');
      await pageA.goto('/messagerie');
      await pageB.goto('/messagerie');

      for (const page of [pageA, pageB]) {
        await page.locator('[data-cy="recipientSearch"]').fill('Direction');
        const destinataire = page.locator('[data-cy="recipientList"] .list-group-item', { hasText: 'Direction' }).first();
        await expect(destinataire).toBeVisible();
        await destinataire.locator('[data-cy="startConversation"]').click();
        await expect(page.locator('[data-cy="threadTitle"]')).toContainText('Direction');
      }

      // Laisse le temps aux deux flux SSE de s'ouvrir.
      await pageB.waitForTimeout(1000);

      const texte = `Temps reel ${Date.now()}`;
      await pageA.locator('[data-cy="messageInput"]').fill(texte);
      await pageA.locator('[data-cy="sendMessage"]').click();

      await expect(pageA.locator('[data-cy="messageThread"]')).toContainText(texte);
      // B reçoit le message sans rechargement de page.
      await expect(pageB.locator('[data-cy="messageThread"]')).toContainText(texte, { timeout: 10000 });
    } finally {
      await contexteA.close();
      await contexteB.close();
    }
  });

  test('une pièce jointe est envoyée et reçue en temps réel', async ({ browser }) => {
    const contexteA = await browser.newContext();
    const contexteB = await browser.newContext();
    const pageA = await contexteA.newPage();
    const pageB = await contexteB.newPage();
    try {
      await login(pageA, 'admin', 'admin');
      await login(pageB, 'admin', 'admin');
      await pageA.goto('/messagerie');
      await pageB.goto('/messagerie');

      for (const page of [pageA, pageB]) {
        await page.locator('[data-cy="recipientSearch"]').fill('Direction');
        const destinataire = page.locator('[data-cy="recipientList"] .list-group-item', { hasText: 'Direction' }).first();
        await expect(destinataire).toBeVisible();
        await destinataire.locator('[data-cy="startConversation"]').click();
        await expect(page.locator('[data-cy="threadTitle"]')).toContainText('Direction');
      }

      await pageB.waitForTimeout(1000);

      const nom = `note-${Date.now()}.txt`;
      await pageA.locator('[data-cy="attachmentInput"]').setInputFiles({
        name: nom,
        mimeType: 'text/plain',
        buffer: Buffer.from('preuve de piece jointe'),
      });
      await expect(pageA.locator('[data-cy="pendingAttachment"]')).toContainText(nom);
      await pageA.locator('[data-cy="sendMessage"]').click();

      await expect(pageA.locator('[data-cy="messageAttachment"]').last()).toContainText(nom);
      await expect(pageB.locator('[data-cy="messageThread"]')).toContainText(nom, { timeout: 10000 });
    } finally {
      await contexteA.close();
      await contexteB.close();
    }
  });

  test("l'administrateur crée un groupe de discussion", async ({ page }) => {
    await login(page, 'admin', 'admin');
    await page.goto('/messagerie');

    await page.locator('[data-cy="newGroupButton"]').click();
    await expect(page.locator('[data-cy="groupForm"]')).toBeVisible();

    await page.locator('[data-cy="groupName"]').fill(`Groupe E2E ${Date.now()}`);

    await page.locator('[data-cy="groupQuery"]').fill('Awa Diop');
    const candidat = page.locator('[data-cy="groupCandidate"]', { hasText: 'Awa Diop' }).first();
    await expect(candidat).toBeVisible();
    await candidat.locator('button').click();

    await page.locator('[data-cy="createGroup"]').click();

    await expect(page.locator('[data-cy="conversationList"]')).toContainText('Groupe E2E');
  });
});
