runtime := "podman"
compose := if runtime == "podman" { "podman compose" } else { "docker-compose" }
export PODMAN_COMPOSE_PROVIDER := "podman-compose"

_default:
	@just --list

bootstrap: verify create start

# mvn checks
verify:
	mvn clean verify

# create container
create:
	{{runtime}} build -f src/test/docker/Dockerfile --tag kancli:1.0 .

# start container
start:
	{{runtime}} run --rm -p 8080:8080 kancli:1.0

# query api
xh path="/api":
	xh GET "localhost:8080{{path}}"

