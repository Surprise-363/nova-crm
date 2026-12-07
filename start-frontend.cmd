@echo off
setlocal
cd /d "%~dp0frontend"
if not exist node_modules (
  echo Installing frontend dependencies...
  npm install --registry=https://registry.npmmirror.com
)
echo Starting NovaCRM frontend at http://127.0.0.1:5174 ...
npm run dev
pause