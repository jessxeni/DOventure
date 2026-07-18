#!/usr/bin/env bash
set -euo pipefail

case "${1:-}" in
  down)
    echo "Stopping DOventure..."
    docker compose down
    exit 0
    ;;
  logs)
    docker compose logs -f
    exit 0
    ;;
esac

echo ""
echo "  DOventure Build Script"
echo "================================"

echo ""
echo "[1/2] Building Maven modules (app + mqtt)..."
mvn clean package -DskipTests -pl app,mqtt -am
echo "Maven build successful."

echo ""
echo "[2/2] Building Docker images and starting services..."
docker compose up --build -d

echo ""
echo "DOventure is running!"
echo ""
echo "  Frontend:       http://localhost"
echo "  Backend API:    http://localhost:8080"
echo "  H2 Console:     http://localhost:8080/h2-console"
echo "  MQTT Broker:    localhost:1883"
echo ""
echo "Logs: ./build.sh logs"
echo "Stop: ./build.sh down"
echo ""
