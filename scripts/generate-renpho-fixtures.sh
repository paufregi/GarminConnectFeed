#!/usr/bin/env bash
set -euo pipefail

if [[ ! -f "local.properties" ]]; then
  echo "local.properties not found in repository root" >&2
  exit 1
fi

prop() {
  local key="$1"
  grep -E "^${key}=" local.properties | head -n1 | cut -d'=' -f2-
}

RENPHO_USERNAME="$(prop "renpho.username")"
RENPHO_PASSWORD="$(prop "renpho.password")"
RENPHO_ENCRYPTION_SECRET="$(prop "renpho.encryption_secret")"
RENPHO_APP_VERSION="$(prop "renpho.app_version")"
RENPHO_PLATFORM="$(prop "renpho.platform")"

if [[ -z "${RENPHO_USERNAME}" || -z "${RENPHO_PASSWORD}" || -z "${RENPHO_ENCRYPTION_SECRET}" ]]; then
  echo "Missing renpho.username, renpho.password, or renpho.encryption_secret in local.properties" >&2
  exit 1
fi

RENPHO_USERNAME="${RENPHO_USERNAME}" \
RENPHO_PASSWORD="${RENPHO_PASSWORD}" \
RENPHO_ENCRYPTION_SECRET="${RENPHO_ENCRYPTION_SECRET}" \
RENPHO_APP_VERSION="${RENPHO_APP_VERSION:-6.6.0-GarminSync}" \
RENPHO_PLATFORM="${RENPHO_PLATFORM:-android-GarminSync}" \
./gradlew :app:testDebugUnitTest --tests "*RenphoFixtureGeneratorTest*"
