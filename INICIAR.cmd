@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>&1
if errorlevel 1 (
  echo Instale o Java 17 ou 21 e abra esta janela novamente.
  echo No CMD: winget install --id Microsoft.OpenJDK.17 --exact
  pause
  exit /b 1
)
if not exist "executavel\ecommerce.jar" (
  echo Gere o JAR conforme o README ou extraia o ZIP completo antes de iniciar.
  pause
  exit /b 1
)
echo Quando aparecer "Started EcommerceApplication", abra http://localhost:8080
echo Para parar o sistema, pressione Ctrl+C.
java -jar "executavel\ecommerce.jar" --spring.profiles.active=local
if errorlevel 1 pause
