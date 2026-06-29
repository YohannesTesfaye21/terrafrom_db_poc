#!/usr/bin/env bash
# Repeatable POC demo: infra up → gateway running → onboard dedicated tenant → verify registry row.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
GATEWAY_ROOT="${GATEWAY_ROOT:-$(dirname "$ROOT")/erp-gateway}"
GATEWAY_URL="${GATEWAY_URL:-http://localhost:18081}"
TENANT_KEY="${TENANT_KEY:-demo$(date +%s)}"

echo "==> Starting infra (Postgres + LocalStack)..."
cd "$ROOT"
make up

echo "==> Terraform init (if needed)..."
make init

echo "==> Checking gateway at $GATEWAY_URL ..."
if ! curl -sf "$GATEWAY_URL/actuator/health" >/dev/null 2>&1 && ! curl -sf "$GATEWAY_URL/swagger-ui.html" >/dev/null 2>&1; then
  echo "Gateway not reachable. Start it in another terminal:"
  echo "  cd $GATEWAY_ROOT && make run"
  exit 1
fi

CODE="$(echo "$TENANT_KEY" | tr '[:lower:]' '[:upper:]')"
DOMAIN="${TENANT_KEY}.erp.local"

echo "==> Onboarding dedicated tenant: $TENANT_KEY"
curl -sf -X POST "$GATEWAY_URL/api/v1/tenants" \
  -H 'Content-Type: application/json' \
  -d "{
    \"tenantKey\": \"$TENANT_KEY\",
    \"code\": \"$CODE\",
    \"domain\": \"$DOMAIN\",
    \"isolationMode\": \"dedicated\",
    \"modules\": [\"erp\", \"hr\"]
  }" | python3 -m json.tool

echo ""
echo "==> Fetching tenant registry row..."
curl -sf "$GATEWAY_URL/api/v1/tenants/$TENANT_KEY" | python3 -m json.tool

echo ""
echo "==> Terraform registry hints (subset)..."
cd "$ROOT/terraform/dev"
AWS_ACCESS_KEY_ID=test AWS_SECRET_ACCESS_KEY=test AWS_DEFAULT_REGION=us-east-1 \
  AWS_ENDPOINT_URL=http://localhost:4566 \
  terraform output -json tenant_registry_hints | python3 -c "
import json, sys
hints = json.load(sys.stdin)
print(json.dumps(hints.get('$TENANT_KEY', {}), indent=2))
"

echo ""
echo "Demo complete for tenant: $TENANT_KEY"
