#!/bin/bash

# Definir valores padrão
ENV=$1

if [ -z "$ENV" ]; then
  ENV="development"
fi

# Navegar para o diretório dos arquivos docker-compose
cd docker/compose

# Executar docker compose
docker-compose -f docker-compose.dev.yml --env-file ../env/.env.$ENV up
