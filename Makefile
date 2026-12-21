
COMPOSE := docker compose

.PHONY: all up down clean fclean re build logs infra-up ci-down

all: up

up:
	$(COMPOSE) up -d --build

infra-up:
	$(COMPOSE) up -d database cache

build:
	$(COMPOSE) build

down:
	$(COMPOSE) down

ci-down:
	$(COMPOSE) down --volumes --remove-orphans

clean: down

fclean:
	$(COMPOSE) down --volumes --remove-orphans

re: fclean up

logs:
	$(COMPOSE) logs -f

