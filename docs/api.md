# API storitve poti

Osnovna pot je `/api/v1`. Natančna pogodba je v [openapi.yaml](../poti-api/src/main/resources/META-INF/openapi.yaml). Operacije so trenutno javne.

## Viri

| Vir | Kanonični URI | Opis |
|---|---|---|
| Pot | `/api/v1/routes` | Izračuna se ob zahtevku in se ne shrani, zato nima identifikatorja. Sestavljena je iz odsekov (`legs`). |

## Operacije

| Metoda | URI | Uspeh | Napake |
|---|---|---|---|
| GET | `/api/v1/routes?originLat=&originLon=&destLat=&destLon=&departAt=` | 200 | 400, 422, 500, 502 |

Vsi parametri so obvezni. `departAt` je čas po RFC 3339; znak `+` v URI zapišemo kot `%2B`.
Časi v odgovoru so v časovnem pasu `Europe/Ljubljana`, z navedenim odmikom.

## Primeri

### Pot z avtobusom

```http
GET /api/v1/routes?originLat=46.05&originLon=14.469&destLat=46.056&destLon=14.508&departAt=2026-12-29T12:00:00%2B01:00
```

`200 OK` (prikazan je le odsek z avtobusom, pred njim in za njim je še hoja):

```json
{
  "status": "OK",
  "departAt": "2026-12-29T12:00:00+01:00",
  "arriveAt": "2026-12-29T12:37:22+01:00",
  "durationSeconds": 2242,
  "legs": [
    {
      "mode": "BUS",
      "from": {"name": "Podmornica", "stopId": "9c17244c-0812-404b-b929-5cdc0591e421", "lat": 46.0472975899299, "lon": 14.4647087905301},
      "to": {"name": "Bavarski dvor", "stopId": "295616c0-387b-4f60-a337-7743cd6be04e", "lat": 46.056209227142, "lon": 14.5054063640051},
      "departAt": "2026-12-29T12:20:00+01:00",
      "arriveAt": "2026-12-29T12:34:00+01:00",
      "durationSeconds": 840,
      "line": "14"
    }
  ]
}
```

### Poti ni

Ni napaka, odgovor je `200 OK`:

```json
{"status": "NO_ROUTE"}
```

### Neveljavni parametri

```http
GET /api/v1/routes?originLat=99&originLon=14.469&destLat=46.056
```

`422`, `Content-Type: application/problem+json`, z vsemi napakami naenkrat:

```json
{
  "type": "https://api.bonradar.si/problems/validation",
  "title": "Unprocessable Content",
  "status": 422,
  "detail": "Request parameters are invalid.",
  "instance": "/api/v1/routes",
  "errors": [
    {"pointer": "departAt", "detail": "must not be null"},
    {"pointer": "destLon", "detail": "must not be null"},
    {"pointer": "originLat", "detail": "must be less than or equal to 90"}
  ]
}
```

## Vrste napak (`type`)

Vse napake so po RFC 9457. Predpona URI je `https://api.bonradar.si/problems/`.

| `type` | Status | Kdaj |
|---|---|---|
| `bad-request` | 400 | vrednosti parametra ni mogoče razčleniti |
| `not-found` | 404 | pot (URI) ne obstaja |
| `validation` | 422 | parameter manjka ali je izven obsega |
| `internal-error` | 500 | nepričakovana napaka, brez podrobnosti |
| `upstream-unavailable` | 502 | vozni red LPP ni na voljo |
| `http-<status>` | ostali | druge napake HTTP, npr. `http-405` |
