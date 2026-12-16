#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"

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
RENPHO_FIXTURE_OUTPUT_DIR="${SCRIPT_DIR}" \
./gradlew :app:testDebugUnitTest --tests "paufregi.connectfeed.data.api.renpho.RenphoFixtureGeneratorTest"

echo "Raw Renpho JSON fixtures generated in ${SCRIPT_DIR}:"
echo "- login.json"
echo "- getTokenTime.json"
echo "- getDeviceInfo.json"
echo "- queryFamilyMemberList.json"
echo "- bodyCompositionScaleCount.json"
echo "- queryAllMeasureDataList.json"
echo "- queryBodyCompositionMeasureData.json"
echo "- allMeasurementPages/page-*.json"
echo "- allMeasurementPages/info.txt"
