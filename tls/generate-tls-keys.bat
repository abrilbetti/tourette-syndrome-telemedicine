
@echo off
REM ---------------------------------------------------------------------------
REM TicTrack - generates the TLS key files and copies them to the modules.
REM
REM Run it ONCE from the project root (Windows):
REM     tls\generate-tls-keys.bat
REM
REM Only one person runs it and commits the result. If each of us generates
REM new keys, the server and the clients of different laptops stop trusting
REM each other. Same steps as generate-tls-keys.sh.
REM ---------------------------------------------------------------------------
setlocal


REM Go to the project root (the folder that contains this "tls" folder)
cd /d "%~dp0.."

REM Use the keytool of JAVA_HOME if it is defined, otherwise the one in the PATH
set "KEYTOOL=keytool"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\keytool.exe" set "KEYTOOL=%JAVA_HOME%\bin\keytool.exe"

REM Same default password as in the factories; it can be changed with this variable
set "PASS=TicTrackTLS2026"
if defined TICTRACK_TLS_PASSWORD set "PASS=%TICTRACK_TLS_PASSWORD%"
set "OUT=tls\generated"

if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"

echo 1/4 Server key pair (RSA 3072) and self-signed certificate
"%KEYTOOL%" -genkeypair -alias tictrack-server -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity 3650 -dname "CN=TicTrack Hospital Server, OU=Telemedicine, O=TicTrack, C=ES" -storetype PKCS12 -keystore "%OUT%\server-keystore.p12" -storepass "%PASS%" -keypass "%PASS%" || goto :error

echo 2/4 Export the server certificate (public part only)
"%KEYTOOL%" -exportcert -rfc -alias tictrack-server -keystore "%OUT%\server-keystore.p12" -storepass "%PASS%" -file "%OUT%\tictrack-server.crt" || goto :error

echo 3/4 Client truststore that contains only that certificate
"%KEYTOOL%" -importcert -noprompt -alias tictrack-server -file "%OUT%\tictrack-server.crt" -storetype PKCS12 -keystore "%OUT%\client-truststore.p12" -storepass "%PASS%" || goto :error

echo 4/4 Unrelated key pair for the 'fake server' test
"%KEYTOOL%" -genkeypair -alias fake-server -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity 3650 -dname "CN=Fake Server, OU=Test, O=Nobody, C=ES" -storetype PKCS12 -keystore "%OUT%\untrusted-keystore.p12" -storepass "%PASS%" -keypass "%PASS%" || goto :error

echo Copying the files to the modules
if not exist server\src\main\resources\tls mkdir server\src\main\resources\tls
if not exist server\src\test\resources\tls mkdir server\src\test\resources\tls
if not exist patient-client\src\main\resources\tls mkdir patient-client\src\main\resources\tls
if not exist patient-client\src\test\resources\tls mkdir patient-client\src\test\resources\tls
if not exist doctor-client\src\main\resources\tls mkdir doctor-client\src\main\resources\tls

REM Server: its private key (main) and the client truststore (only for its tests)
copy /y "%OUT%\server-keystore.p12" server\src\main\resources\tls\ >nul
copy /y "%OUT%\client-truststore.p12" server\src\test\resources\tls\ >nul

REM Clients: only the truststore (they never get the private key)
copy /y "%OUT%\client-truststore.p12" patient-client\src\main\resources\tls\ >nul
copy /y "%OUT%\client-truststore.p12" doctor-client\src\main\resources\tls\ >nul

REM Patient tests: a real server key and a fake one, to start test servers
copy /y "%OUT%\server-keystore.p12" patient-client\src\test\resources\tls\ >nul
copy /y "%OUT%\untrusted-keystore.p12" patient-client\src\test\resources\tls\ >nul

echo Done.
endlocal
exit /b 0

:error
echo ERROR: keytool failed. Check that a JDK is installed (keytool is in its bin folder).
endlocal
exit /b 1