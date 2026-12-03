import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

/**
 * Mesure les ecritures metier auditees.
 *
 * Chaque utilisateur virtuel met a jour sa propre annonce : les lignes ne se
 * bloquent pas entre elles et le chemin teste est bien la transaction metier
 * suivie de l'ecriture d'audit. Les annonces creees sont archivees au teardown.
 */
export const options = {
  insecureSkipTLSVerify: __ENV.INSECURE === 'true',
  scenarios: {
    ecritures_auditees: {
      executor: 'constant-vus',
      exec: 'ecriture',
      vus: 20,
      duration: '20s',
      gracefulStop: '5s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<800'],
  },
  summaryTrendStats: ['avg', 'min', 'med', 'p(90)', 'p(95)', 'p(99)', 'max'],
};

function entetes(token) {
  return { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' };
}

function corps(titre) {
  return JSON.stringify({
    titre,
    contenu: 'Charge de test sur les ecritures auditees.',
    roles: [],
    classeIds: [],
    dateExpiration: null,
    epinglee: false,
  });
}

export function setup() {
  const authentification = http.post(
    `${BASE_URL}/api/authenticate`,
    JSON.stringify({ username: __ENV.DOUSCHOOL_USER || 'admin', password: __ENV.DOUSCHOOL_PASSWORD || 'admin' }),
    { headers: { 'Content-Type': 'application/json' } },
  );
  if (authentification.status !== 200) {
    throw new Error(`Authentification impossible (${authentification.status}).`);
  }
  const token = authentification.json('id_token');
  const identifiant = Date.now().toString();
  const ids = [];
  for (let index = 0; index < 20; index++) {
    const creation = http.post(`${BASE_URL}/api/annonces`, corps(`Audit ${identifiant} ${index}`), {
      headers: entetes(token),
      tags: { endpoint: 'creation-annonce' },
    });
    if (creation.status !== 201) {
      throw new Error(`Creation d'annonce impossible (${creation.status}) : ${creation.body}`);
    }
    ids.push(creation.json('id'));
  }
  return { token, ids };
}

export function ecriture(data) {
  const id = data.ids[(__VU - 1) % data.ids.length];
  const response = http.put(`${BASE_URL}/api/annonces/${id}`, corps(`Audit maj ${__VU}`), {
    headers: entetes(data.token),
    tags: { endpoint: 'mise-a-jour-annonce' },
  });
  check(response, { 'ecriture auditee acceptee': r => r.status === 200 });
  sleep(0.1);
}

export function teardown(data) {
  for (const id of data.ids) {
    http.del(`${BASE_URL}/api/annonces/${id}`, null, { headers: entetes(data.token) });
  }
}

export function handleSummary(data) {
  const metrics = {};
  for (const [nom, mesure] of Object.entries(data.metrics)) {
    metrics[nom] = mesure.values;
  }
  return {
    'target/loadtest/audit-summary.json': JSON.stringify({ metrics }, null, 2),
  };
}
