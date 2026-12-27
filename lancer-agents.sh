#!/usr/bin/env bash
# Lance les 3 agents de la demo dans un seul terminal. Ctrl+C les arrete tous.
# Avant : compiler le projet et demarrer le serveur.
cd "$(dirname "$0")" || exit 1

trap 'kill $(jobs -p) 2>/dev/null' EXIT # a la fin du script, on arrete les agents
trap 'exit' INT TERM

for config in agent agent2 agent3; do
    java -cp out agent.AgentMain "config/$config.properties" &
done
wait
