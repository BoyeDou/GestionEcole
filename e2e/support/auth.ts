import { expect, type Page } from '@playwright/test';

export async function login(page: Page, username: string, password: string): Promise<void> {
  await page.goto('/login');
  await page.locator('[data-cy="username"]').fill(username);
  await page.locator('[data-cy="password"]').fill(password);
  await page.locator('[data-cy="submit"]').click();
  await expect(page).not.toHaveURL(/\/login/);
}

export async function authenticationToken(page: Page): Promise<string> {
  const token = await page.evaluate(() => sessionStorage.getItem('jhi-authenticationToken') ?? localStorage.getItem('jhi-authenticationToken'));
  expect(token).toBeTruthy();
  return JSON.parse(token as string) as string;
}
