#!/usr/bin/env bash
set -euo pipefail
GRADLE_VERSION=9.6.0
JAVA_VERSION=$(java -version 2>&1 | sed -n '1s/.*version "\([0-9]*\).*/\1/p')
if [[ -z "${JAVA_VERSION}" || "${JAVA_VERSION}" -lt 25 ]]; then
  echo "Java 25 or newer is required. Detected: ${JAVA_VERSION:-not found}." >&2
  exit 1
fi
BOOTSTRAP_ROOT="${HOME}/.gradle/bootstrap"
GRADLE_HOME="${BOOTSTRAP_ROOT}/gradle-${GRADLE_VERSION}"
if [[ ! -x "${GRADLE_HOME}/bin/gradle" ]]; then
  mkdir -p "${BOOTSTRAP_ROOT}"
  ZIP="${TMPDIR:-/tmp}/gradle-${GRADLE_VERSION}-bin.zip"
  curl -fL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "${ZIP}"
  unzip -q -o "${ZIP}" -d "${BOOTSTRAP_ROOT}"
  rm -f "${ZIP}"
fi
if [[ "$#" -eq 0 ]]; then set -- buildFull buildVisuals; fi
"${GRADLE_HOME}/bin/gradle" "$@"
