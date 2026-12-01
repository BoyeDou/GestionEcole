import { expect, type APIResponse, type Page } from '@playwright/test';

import { authenticationToken } from './auth';

export const FIXTURE_ELEVE = {
  prenom: 'E2EFixture',
  nom: 'Diop',
};

export const FIXTURE_CLASSE = 'E2E-FIXTURE-CLASSE';

export interface FixtureEleve {
  id: number;
  matricule: string;
  prenom: string;
  nom: string;
}

export interface FixtureClasse {
  id: number;
  nomclasse: string;
}

export interface FixturePaiement {
  id: number;
  montant: number;
  annule: boolean;
  eleve?: { id: number } | null;
}

export interface E2EFixture {
  eleve: FixtureEleve;
  classe: FixtureClasse;
  paiementActif: FixturePaiement;
  paiementAnnule: FixturePaiement;
}

interface PageResponse<T> {
  content?: T[];
}

async function lire<T>(response: APIResponse, action: string): Promise<T> {
  if (!response.ok()) {
    throw new Error(`${action} a échoué (${response.status()}) : ${await response.text()}`);
  }
  return (await response.json()) as T;
}

function liste<T>(body: T[] | PageResponse<T>): T[] {
  return Array.isArray(body) ? body : (body.content ?? []);
}

/**
 * Garantit un jeu de données minimal et réutilisable pour les scénarios E2E :
 * un élève nommé Diop, une classe, leur inscription et deux paiements (un actif,
 * un annulé). La base de la CI étant vierge, ces données ne doivent pas être
 * supposées présentes. Les fixtures restent actives entre deux exécutions afin
 * de rester idempotentes.
 */
export async function ensureE2EFixture(page: Page): Promise<E2EFixture> {
  const jwt = await authenticationToken(page);
  const headers = { Authorization: `Bearer ${jwt}` };

  const eleve = await ensureEleve(page, headers);
  const classe = await ensureClasse(page, headers);
  await ensureInscription(page, headers, eleve, classe);
  const { paiementActif, paiementAnnule } = await ensurePaiements(page, headers, eleve);

  return { eleve, classe, paiementActif, paiementAnnule };
}

async function ensureEleve(page: Page, headers: { Authorization: string }): Promise<FixtureEleve> {
  // Le matricule est généré par le serveur : on identifie la fixture par son nom.
  const recherche = await page.request.get(`/api/search?q=${encodeURIComponent(FIXTURE_ELEVE.prenom)}`, { headers });
  const resultats = await lire<{ resultats?: Array<{ type: string; id: number; libelle: string }> }>(recherche, 'recherche de l’élève E2E');
  const existant = resultats.resultats?.find(
    item => item.type === 'ELEVE' && item.libelle === `${FIXTURE_ELEVE.prenom} ${FIXTURE_ELEVE.nom}`,
  );
  if (existant) {
    const detail = await page.request.get(`/api/eleves/${existant.id}`, { headers });
    return lire<FixtureEleve>(detail, 'lecture de l’élève E2E');
  }
  const creation = await page.request.post('/api/eleves', {
    headers,
    data: {
      ...FIXTURE_ELEVE,
      sexe: 'M',
      datnaiss: '2012-01-15',
      adresse: 'Dakar',
    },
  });
  return lire<FixtureEleve>(creation, 'création de l’élève E2E');
}

async function ensureClasse(page: Page, headers: { Authorization: string }): Promise<FixtureClasse> {
  const response = await page.request.get('/api/classes', { headers });
  const classes = await lire<FixtureClasse[]>(response, 'liste des classes');
  const existante = classes.find(item => item.nomclasse === FIXTURE_CLASSE);
  if (existante) {
    return existante;
  }
  const creation = await page.request.post('/api/classes', {
    headers,
    data: { nomclasse: FIXTURE_CLASSE, matieres: [] },
  });
  return lire<FixtureClasse>(creation, 'création de la classe E2E');
}

async function ensureInscription(
  page: Page,
  headers: { Authorization: string },
  eleve: FixtureEleve,
  classe: FixtureClasse,
): Promise<void> {
  const response = await page.request.get('/api/inscriptions?page=0&size=500', { headers });
  const inscriptions = liste(
    await lire<
      | Array<{ eleve?: { id: number } | null; classe?: { id: number } | null }>
      | PageResponse<{ eleve?: { id: number } | null; classe?: { id: number } | null }>
    >(response, 'liste des inscriptions'),
  );
  const existante = inscriptions.some(item => item.eleve?.id === eleve.id && item.classe?.id === classe.id);
  if (existante) {
    return;
  }
  const creation = await page.request.post('/api/inscriptions', {
    headers,
    data: {
      dateinscription: new Date().toISOString().slice(0, 10),
      anneeScolaire: '2026-2027',
      classe: { id: classe.id },
      eleve: { id: eleve.id },
    },
  });
  expect(creation.ok(), `création de l’inscription E2E (${creation.status()})`).toBeTruthy();
}

async function ensurePaiements(
  page: Page,
  headers: { Authorization: string },
  eleve: FixtureEleve,
): Promise<{ paiementActif: FixturePaiement; paiementAnnule: FixturePaiement }> {
  const response = await page.request.get('/api/paiements', { headers });
  const paiements = await lire<FixturePaiement[]>(response, 'liste des paiements');
  const propres = paiements.filter(item => item.eleve?.id === eleve.id);

  let paiementActif = propres.find(item => !item.annule);
  if (!paiementActif) {
    paiementActif = await creerPaiement(page, headers, eleve, 15000, 'Frais E2E');
  }

  let paiementAnnule = propres.find(item => item.annule);
  if (!paiementAnnule) {
    const provisoire = await creerPaiement(page, headers, eleve, 5000, 'Frais E2E annulé');
    const annulation = await page.request.put(`/api/paiements/${provisoire.id}/annuler`, {
      headers,
      data: { motif: 'Test E2E' },
    });
    paiementAnnule = await lire<FixturePaiement>(annulation, 'annulation du paiement E2E');
  }

  return { paiementActif, paiementAnnule };
}

async function creerPaiement(
  page: Page,
  headers: { Authorization: string },
  eleve: FixtureEleve,
  montant: number,
  libelle: string,
): Promise<FixturePaiement> {
  const creation = await page.request.post('/api/paiements', {
    headers,
    data: {
      montant,
      datepaiement: new Date().toISOString().slice(0, 10),
      modepaiement: 'Espèces',
      libelle,
      eleve: { id: eleve.id },
    },
  });
  return lire<FixturePaiement>(creation, `création du paiement E2E « ${libelle} »`);
}
