# Convenience commands for the Online Judge stack.
.PHONY: help sandbox up down logs backend-test worker-test frontend-build clean

help:
	@echo "Targets:"
	@echo "  make sandbox        Build the cpp/java/python judge sandbox images"
	@echo "  make up             Build & start the full stack (detached)"
	@echo "  make down           Stop and remove the stack"
	@echo "  make logs           Tail all service logs"
	@echo "  make backend-test   Run backend unit tests"
	@echo "  make worker-test    Run judge-worker unit tests"
	@echo "  make frontend-build Type-check & build the SPA"
	@echo "  make clean          Remove volumes (DESTROYS DATA)"

sandbox:
	./judge-worker/sandbox/build-images.sh

up: sandbox
	docker compose up --build -d

down:
	docker compose down

logs:
	docker compose logs -f

backend-test:
	cd backend && mvn -q test

worker-test:
	cd judge-worker && mvn -q test

frontend-build:
	cd frontend && npm install && npm run build

clean:
	docker compose down -v
