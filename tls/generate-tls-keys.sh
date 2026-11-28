

#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# TicTrack - generates the TLS key files and copies them to the modules.
#
# Run it ONCE from the project root (macOS / Linux):
#     bash tls/generate-tls-keys.sh
#
# Only one person runs it and commits the result. If each of us generates
# new keys, the server and the clients of different laptops stop trusting
# each other.
#
# What it creates:
#   server-keystore.p12   server private key + self-signed certificate (SECRET)
#   client-truststore.p12 only the server certificate (public)
#   untrusted-keystore.p12 a second, unrelated key pair, used only by the
#                          test that checks that a fake server is rejected
# ---------------------------------------------------------------------------
set -e

# Go to the project root (the folder that contains this "tls" folder)
cd "$(dirname "$0")/.."

# Use the keytool of JAVA_HOME if it is defined, otherwise the one in the PATH
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/keytool" ]; then
  KEYTOOL="$JAVA_HOME/bin/keytool"
else
  KEYTOOL="keytool"
fi

# Same default password as in the factories; it can be changed with this variable
PASS="${TICTRACK_TLS_PASSWORD:-TicTrackTLS2026}"
OUT="tls/generated"
VALIDITY_DAYS=3650

rm -rf "$OUT"
mkdir -p "$OUT"

echo "1/4 Server key pair (RSA 3072) and self-signed certificate"
"$KEYTOOL" -genkeypair -alias tictrack-server \
  -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity "$VALIDITY_DAYS" \
  -dname "CN=TicTrack Hospital Server, OU=Telemedicine, O=TicTrack, C=ES" \
  -storetype PKCS12 -keystore "$OUT/server-keystore.p12" \
  -storepass "$PASS" -keypass "$PASS"

echo "2/4 Export the server certificate (public part only)"
"$KEYTOOL" -exportcert -rfc -alias tictrack-server \
  -keystore "$OUT/server-keystore.p12" -storepass "$PASS" \
  -file "$OUT/tictrack-server.crt"

echo "3/4 Client truststore that contains only that certificate"
"$KEYTOOL" -importcert -noprompt -alias tictrack-server \
  -file "$OUT/tictrack-server.crt" \
  -storetype PKCS12 -keystore "$OUT/client-truststore.p12" -storepass "$PASS"

echo "4/4 Unrelated key pair for the 'fake server' test"
"$KEYTOOL" -genkeypair -alias fake-server \
  -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity "$VALIDITY_DAYS" \
  -dname "CN=Fake Server, OU=Test, O=Nobody, C=ES" \
  -storetype PKCS12 -keystore "$OUT/untrusted-keystore.p12" \
  -storepass "$PASS" -keypass "$PASS"

echo "Copying the files to the modules"
mkdir -p server/src/main/resources/tls server/src/test/resources/tls \
         patient-client/src/main/resources/tls patient-client/src/test/resources/tls \
         doctor-client/src/main/resources/tls

# Server: its private key (main) and the client truststore (only for its tests)
cp "$OUT/server-keystore.p12"    server/src/main/resources/tls/
cp "$OUT/client-truststore.p12"  server/src/test/resources/tls/

# Clients: only the truststore (they never get the private key)
cp "$OUT/client-truststore.p12"  patient-client/src/main/resources/tls/
cp "$OUT/client-truststore.p12"  doctor-client/src/main/resources/tls/

# Patient tests: a real server key and a fake one, to start test servers
cp "$OUT/server-keystore.p12"    patient-client/src/test/resources/tls/
cp "$OUT/untrusted-keystore.p12" patient-client/src/test/resources/tls/

echo "Done. Certificate fingerprint (SHA-256):"
"$KEYTOOL" -list -keystore "$OUT/client-truststore.p12" -storepass "$PASS" | grep -i "SHA-256" || true