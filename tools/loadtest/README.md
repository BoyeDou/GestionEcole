# Scénario de charge

Le scénario `charge.js` mesure les lectures authentifiées et la vérification
publique des reçus par QR code.

## Installation de k6

Télécharger k6 v2.4.0 pour Windows et le décompresser dans `tools/k6` :

```powershell
New-Item -ItemType Directory -Path tools/k6 -Force
Invoke-WebRequest `
  -Uri https://github.com/grafana/k6/releases/download/v2.4.0/k6-v2.4.0-windows-amd64.zip `
  -OutFile tools/k6/k6.zip
Expand-Archive tools/k6/k6.zip -DestinationPath tools/k6 -Force
```

Le binaire se trouve alors dans
`tools/k6/k6-v2.4.0-windows-amd64/k6.exe`.

## Exécution

```powershell
powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1
```

Le scénario `audit.js` mesure les écritures métier auditées (mises à jour
d'annonces) et vérifie que le journal d'audit ne bloque pas les transactions :

```powershell
powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1 -Script audit.js
```

Pour la pile de production locale derrière Caddy (certificat interne), utiliser
HTTPS avec `-Insecure` :

```powershell
powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1 -BaseUrl https://localhost -Insecure
```

Le secret de vérification QR est lu automatiquement dans `.env`.

Options utiles :

```powershell
# Autre adresse
powershell -ExecutionPolicy Bypass -File tools/loadtest/run.ps1 -BaseUrl http://192.168.1.20:8080

# Autre compte
$env:DOUSCHOOL_USER = "admin"
$env:DOUSCHOOL_PASSWORD = "motdepasse"
```

Pour la vérification QR, relever la limite de débit de l'application avant la
mesure (`RATE_LIMIT_VERIFICATION_PER_MINUTE=100000`) et la rétablir ensuite.
Les résultats et leur interprétation sont dans [docs/CHARGE.md](../../docs/CHARGE.md).
