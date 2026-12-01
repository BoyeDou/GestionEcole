import { createHmac } from 'node:crypto';

export const VERIFICATION_SECRET = process.env.VERIFICATION_SECRET ?? 'douschool-verification-dev-secret';

/**
 * Construit un jeton de verification identique a celui emis par le backend.
 * Le contenu attendu est par exemple `RECU|12` ou `BULLETIN|12|1|12.5`.
 */
export function signer(contenu: string): string {
  const charge = Buffer.from(contenu, 'utf8').toString('base64url');
  const signature = createHmac('sha256', VERIFICATION_SECRET).update(charge).digest('base64url');
  return `${charge}.${signature}`;
}
