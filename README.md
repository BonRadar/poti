# poti

Mikrostoritev sistema BonRadar, ki izračuna pot med dvema točkama v Ljubljani (hoja in avtobus LPP) za podan čas odhoda.

## Odgovornosti

- `GET /api/v1/routes`: ena pot A → B (povratno pot odjemalec zahteva z ločenim klicem).
- Vozni red LPP (datoteka GTFS) prenese ob zagonu, ga hrani v pomnilniku in enkrat na dan osveži. Baze nima.
- Išče samo poti brez prestopanja: peš (do 2,5 km) ali peš, ena avtobusna linija in peš (do 800 m do postaje).

Opis API: [docs/api.md](docs/api.md), pogodba: [openapi.yaml](poti-api/src/main/resources/META-INF/openapi.yaml).

## Zgradba

| Mapa | Vsebina |
|---|---|
| `poti-api` | pogodba OpenAPI, vir REST, preslikava napak, kontrole zdravja; edina zagonljiva aplikacija |
| `poti-services` | domena, izračun poti, vrata `TransitProvider` in branje GTFS |
| `k8s` | manifesti za Kubernetes |

## Predpogoji

- JDK 25 (Temurin). Mavena ni treba namestiti, ker ga prenese `./mvnw`.
- Docker za zagon v vsebniku.
- `kind` in `kubectl` za zagon v Kubernetesu.
- Internetna povezava do `data.lpp.si`.

## Namestitev

```shell
git clone https://github.com/BonRadar/poti.git
cd poti
```

Vsi ukazi spodaj se izvajajo v korenu repozitorija.

## Razvojni način

```shell
# zažene storitev in ob spremembi kode naloži novo različico
./mvnw quarkus:dev
```

Ob zagonu storitev prenese vozni red, zato `/q/health/ready` nekaj sekund vrača 503.

| Naslov | Vsebina |
|---|---|
| <http://localhost:8080/q/swagger-ui> | Swagger UI (samo v razvojnem načinu) |
| <http://localhost:8080/q/openapi> | pogodba OpenAPI |
| <http://localhost:8080/q/health> | stanje storitve (`/live`, `/ready`, `/started`) |

## Testi

```shell
# prevede kodo in požene vse teste; testi LPP ne kličejo
./mvnw verify

# samo en testni razred
./mvnw test -pl poti-services -Dtest=RouteServiceTest

# preveri pogodbo (potrebuje Node.js)
npx --yes @stoplight/spectral-cli@6.17.1 lint poti-api/src/main/resources/META-INF/openapi.yaml
```

CI ob vsakem PR požene `verify`, Spectral in `oasdiff` (nezdružljive spremembe pogodbe).

## Gradnja

```shell
./mvnw package
java -jar poti-api/target/quarkus-app/quarkus-run.jar
```

## Zagon v vsebniku

```shell
docker compose up -d --build
curl localhost:8080/q/health/ready
docker compose down
```

## Zagon v Kubernetesu (kind)

```shell
kind create cluster --name prpo
docker build -t poti:1.0.0 .
kind load docker-image poti:1.0.0 --name prpo
kubectl apply -f k8s/
kubectl rollout status deployment/poti
kubectl port-forward service/poti 8080:8080
```

Če sliko znova zgradiš z isto oznako, jo po `kind load` uveljavi z `kubectl rollout restart deployment/poti`.

## Okoljske spremenljivke

| Spremenljivka | Privzeto | Pomen |
|---|---|---|
| `QUARKUS_HTTP_PORT` | `8080` | vrata storitve |
| `QUARKUS_REST_CLIENT_LPP_URL` | `https://data.lpp.si/api` | naslov LPP |
| `QUARKUS_REST_CLIENT_LPP_CONNECT_TIMEOUT` | `5000` | časovna omejitev povezave v ms |
| `QUARKUS_REST_CLIENT_LPP_READ_TIMEOUT` | `60000` | časovna omejitev prenosa v ms |
| `BONRADAR_GTFS_CHECK_INTERVAL` | `5m` | kako pogosto preveri, ali je treba vozni red prenesti |
