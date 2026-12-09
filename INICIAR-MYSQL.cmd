@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>&1
if errorlevel 1 (
  echo Instale o Java 17 ou 21 e reabra o terminal.
  pause
  exit /b 1
)
if not exist "executavel\ecommerce.jar" (
  echo Extraia o ZIP completo ou gere o executavel conforme o README.
  pause
  exit /b 1
)
docker info >nul 2>&1
if errorlevel 1 (
  echo Abra o Docker Desktop e aguarde o mecanismo iniciar.
  pause
  exit /b 1
)

if not defined MYSQL_HOST_PORT set "MYSQL_HOST_PORT=3307"
if not defined MYSQL_APP_PASSWORD set "MYSQL_APP_PASSWORD=pedidos_local"

echo Iniciando o MySQL no Docker...
docker compose up -d --wait --wait-timeout 240 --remove-orphans banco
if errorlevel 1 (
  echo Confira a mensagem acima ou execute docker compose logs banco.
  pause
  exit /b 1
)

set "DB_URL=jdbc:mysql://127.0.0.1:%MYSQL_HOST_PORT%/ecommerce?allowPublicKeyRetrieval=true&sslMode=DISABLED"
set "DB_USER=pedidos"
set "DB_PASSWORD=%MYSQL_APP_PASSWORD%"

echo Iniciando o Spring Boot no Windows. Aguarde "Started EcommerceApplication".
echo Acesse http://localhost:8080
echo Para parar o Spring Boot, pressione Ctrl+C.
echo Para parar o MySQL mantendo os dados, execute docker compose down.
java -jar "executavel\ecommerce.jar" --server.address=127.0.0.1 --server.port=8080
if errorlevel 1 (
  pause
  exit /b 1
)
