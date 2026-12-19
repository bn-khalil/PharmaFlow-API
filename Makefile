COMPOSE := docker compose

.PHONY: all up down clean fclean re build logs

all: up

up:
    $(COMPOSE) up -d --build

build:
	$(COMPOSE) build

down:
	$(COMPOSE) down

clean: down

fclean:
	$(COMPOSE) down --volumes --remove-orphans

re: fclean up

logs:
	$(COMPOSE) logs -f
