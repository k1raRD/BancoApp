#!/bin/bash
set -e

echo "========================================"
echo "  Banco App — Despliegue Completo"
echo "========================================"

# ── Compilar backend ──────────────────────
echo ""
echo "▶ Compilando backend..."
cd Backend/banco-app
mvn clean package -DskipTests -q
cd ../..
echo "✅ Backend compilado"

# ── Levantar servicios ────────────────────
echo ""
echo "▶ Levantando servicios..."
DOCKER_BUILDKIT=0 docker-compose down --remove-orphans
DOCKER_BUILDKIT=0 docker-compose up --build -d

# ── Esperar a que estén listos ────────────
echo ""
echo "▶ Esperando que los servicios estén listos..."
sleep 5

echo ""
echo "========================================"
echo "  ✅ Despliegue completado"
echo "========================================"
echo ""
echo "  🗄  PostgreSQL  → localhost:5432"
echo "  🚀 Backend     → http://localhost:8080/api"
echo "  🌐 Frontend    → http://localhost:4200"
echo ""
echo "  Ver logs: docker-compose logs -f"
echo "========================================"