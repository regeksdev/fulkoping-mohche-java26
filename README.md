# Fulköpings Köp och Sälj

## Projektets mål och funktionalitet

Fulköpings Köp och Sälj är en digital anslagstavla för köp och försäljning av begagnade saker.

- **Servern** är ett REST API byggt med Java och Spring Boot. API:t kan lista, visa, skapa, uppdatera och radera annonser. Servern tilldelar id och validerar bland annat rubrik, pris och säljarens kontaktuppgifter.
- **Klienten** är ett Java-program med en terminalmeny. Den använder `AdApi` för att skicka HTTP-anrop och läser och skriver JSON med Jackson. Den lagrar inga annonser lokalt.

Annonserna lagras i serverns minne och försvinner när servern startas om. Pinkod (VG1), lagring i JSON-fil (VG2) och sortering (VG3) är inte implementerade.

## Krav

- Java 25 (JDK)
- Båda projekten har Maven Wrapper, så du behöver inte installera Maven separat.
- `curl` behövs för att köra API-exemplen.

## Starta servern

Kör från repots rot i PowerShell på Windows:

```powershell
cd server
.\mvnw.cmd spring-boot:run
```

På macOS och Linux:

```bash
cd server
./mvnw spring-boot:run
```

Servern startar på http://localhost:8080.

## Starta klienten

Låt servern köra och öppna ett nytt terminalfönster i repots rot. Kör i PowerShell på Windows:

```powershell
cd client
.\mvnw.cmd -q compile exec:java
```

På macOS och Linux:

```bash
cd client
./mvnw -q compile exec:java
```

Skriv ett menyval och tryck Enter. Följ sedan frågorna i terminalen:

| Val | Åtgärd |
| --- | --- |
| `1` | Lista alla annonser med id, rubrik och pris. |
| `2` | Visa all information om en annons med ett angivet id. |
| `3` | Skapa en annons. Ange säljarens namn och minst en kontaktväg: e-post eller telefon. |
| `4` | Ändra priset på en annons. Ange id och nytt pris i hela kronor. |
| `5` | Radera en annons genom att ange dess id. |
| `0` | Avsluta klienten. |

Menyn visar ett meddelande om inmatningen är ogiltig eller om annonsen saknas.

## Exempel på API-anrop

Exemplen förutsätter att servern kör på port 8080. Kör kommandona i Bash (till exempel Git Bash på Windows). `-i` visar statusraden och svarshuvudena tillsammans med svarskroppen.

### 1. GET – lista annonser

```bash
curl -i http://localhost:8080/api/ads
```

Förväntat svar på en nystartad server: `200 OK` med `[]` som svarskropp. Finns det annonser innehåller JSON-listan dem.

### 2. POST – skapa en annons

```bash
curl -i -X POST http://localhost:8080/api/ads \
  -H "Content-Type: application/json" \
  -d '{"subject":"Barncykel","description":"Välanvänd men hel.","price":300,"seller":{"name":"Anna","email":"anna@example.com","phone":null}}'
```

Förväntat svar: `201 Created`. Svarskroppen innehåller den skapade annonsen som JSON, inklusive dess nya id. För den första annonsen på en nystartad server är id:t `1` och svarshuvudet är `Location: /api/ads/1`. Ogiltiga annonsuppgifter ger `400 Bad Request`.

### 3. DELETE – radera annonsen

Använd id:t från POST-svaret. Byt ut `1` i kommandot om servern tilldelade ett annat id.

```bash
curl -i -X DELETE http://localhost:8080/api/ads/1
```

Förväntat svar: `204 No Content` med tom svarskropp. Om id:t inte finns, till exempel om du kör samma DELETE igen, blir svaret `404 Not Found`.
