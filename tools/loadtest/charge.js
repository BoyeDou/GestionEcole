import crypto from 'k6/crypto';
import encoding from 'k6/encoding';
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const SECRET = __ENV.VERIFICATION_SECRET || 'douschool-verification-dev-secret';

/**
 * Test de charge Dou School.
 *
 * Deux scenarios simultanes :
 *  - lectures authentifiees : annonces, paiements, eleves, conversations ;
 *  - verification publique de recus par QR code.
 *
 * La limitation de debit de la verification doit etre relevee pour la mesure :
 * RATE_LIMIT_VERIFICATION_PER_MINUTE=100000 (valeur de production : 30).
 */
export const options = {
  insecureSkipTLSVerify: __ENV.INSECURE === 'true',
  scenarios: {
    lectures: {
      executor: 'ramping-vus',
      exec: 'lecture',
      startVUs: 5,
      stages: [
        { duration: '10s', target: 20 },
        { duration: '20s', target: 20 },
        { duration: '5s', target: 0 },
      ],
      gracefulStop: '5s',
    },
    verification_qr: {
      executor: 'constant-vus',
      exec: 'verification',
      vus: 20,
      duration: '35s',
      startTime: '5s',
      gracefulStop: '5s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    'http_req_duration{scenario:lectures}': ['p(95)<800'],
    'http_req_duration{scenario:verification_qr}': ['p(95)<800'],
  },
  summaryTrendStats: ['avg', 'min', 'med', 'p(90)', 'p(95)', 'p(99)', 'max'],
};

function signer(contenu) {
  const charge = encoding.b64encode(contenu, 'rawurl');
  const signature = crypto.hmac('sha256', SECRET, charge, 'base64url').replace(/=+$/, '');
  return `${charge}.${signature}`;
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
  const paiements = http.get(`${BASE_URL}/api/paiements`, { headers: { Authorization: `Bearer ${token}` } }).json();
  const paiement = paiements.find(item => !item.annule);
  if (!paiement) {
    throw new Error('Aucun paiement actif pour le test de verification.');
  }
  return { token, tokenRecu: signer(`RECU|${paiement.id}`) };
}

export function lecture(data) {
  const headers = { Authorization: `Bearer ${data.token}` };
  const endpoints = [
    '/api/annonces',
    '/api/paiements',
    '/api/eleves?page=0&size=20',
    '/api/messages/conversations',
    '/api/messages/unread-count',
  ];
  const endpoint = endpoints[Math.floor(Math.random() * endpoints.length)];
  const response = http.get(`${BASE_URL}${endpoint}`, { headers, tags: { endpoint } });
  check(response, { 'lecture acceptee': r => r.status === 200 });
  sleep(Math.random() * 0.3 + 0.2);
}

export function verification(data) {
  const response = http.get(`${BASE_URL}/api/public/verification/${data.tokenRecu}`, {
    tags: { endpoint: 'verification-qr' },
  });
  check(response, {
    'verification acceptee': r => r.status === 200,
    'document valide': r => r.status === 200 && r.json('valide') === true,
  });
  sleep(Math.random() * 0.05 + 0.05);
}

export function handleSummary(data) {
  const metrics = {};
  for (const [nom, mesure] of Object.entries(data.metrics)) {
    metrics[nom] = mesure.values;
  }
  return {
    'target/loadtest/summary.json': JSON.stringify({ metrics }, null, 2),
  };
}
