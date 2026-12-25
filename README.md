# Telegram bot with Spring Boot

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

A Telegram bot in French that tells jokes, gives the weather and finds films. It shows how to build a small Java service that depends on three external APIs, and that keeps working when one of them fails.

```mermaid
flowchart LR
    T[Telegram] -- long polling --> P[UpdatePoller]
    P --> B[Bot]
    B --> C[one class per command]
    R[REST API] --> S
    C --> S[JokeService<br>WeatherService<br>FilmService]
    S --> D[(H2 file)]
    S --> W[OpenWeather]
    S --> O[OMDb]
```

## What it understands

| Message | Answer |
|---|---|
| `blague`, `bonne blague`, `blague nulle` | A joke, chosen by its rating |
| `ajoute blague \| titre \| texte \| note` | Adds a joke |
| `modifie blague \| id \| titre \| texte \| note` | Changes a joke |
| `supprime blague 3` | Deletes a joke |
| `météo Paris`, `météo Lyon demain` | The weather, with a forecast on request |
| `film matrix`, or `film` and then a word | Up to three films with this word in the title |
| `/help` | This list |

## Run it

You need Docker, a token from [BotFather](https://t.me/BotFather), and free keys from OpenWeather and OMDb.

```bash
cp .env.example .env    # then fill in the values
docker build -t telegram-bot .
docker run -d --name bot --env-file .env -v bot-data:/data -p 127.0.0.1:9090:9090 telegram-bot
docker ps               # "healthy" means that the bot hears Telegram
```

The bot also has a small REST API: `/jokes`, `/jokes/random`, `/weather?city=`, `/films?title=` and `/messages`. Each call needs the `API_TOKEN` from `.env`:

```bash
curl -H "Authorization: Bearer <API_TOKEN>" localhost:9090/jokes
```

## Test it

```bash
mvn test                # needs Java 21, but no secret and no network access to the three APIs
```

CI runs the tests, builds the image, starts the container and waits until it is healthy.

## How it works

- **Long polling.** Telegram holds each request open for up to 25 seconds and answers at the first message. The replies are fast, and the bot needs no public address, which a webhook would need.
- **One class per command.** Each command implements `BotCommand`. A new command is a new class; the other classes do not change.
- **One bad message cannot block the bot.** The poller moves on after an error, so the same message does not come back for ever.
- **Failures are expected.** Each HTTP client has timeouts. The user gets a clear message when a service is down.
- **The health check is about the job, not the process.** It fails when the bot has not reached Telegram for 2 minutes.
- **The jokes survive a restart.** They are in an H2 file in a Docker volume, and Flyway creates the table. One small bot does not need a database server.
- **Secrets stay out of Git and out of the logs.** They come from environment variables, and the application stops at the start if one is missing. The Telegram URL contains the token, so errors never include the URL.

## Limits

- Everybody who finds the bot can add, change and delete jokes.
- Only one copy can run: Telegram refuses two pollers for one bot, and H2 locks its file.
- The film conversation is in memory, so a restart forgets that the bot was waiting for a title.
- OMDb searches in the titles, mostly in English. It has no search by genre.
- The tests use fake answers from the three services, not the real ones.

## Credits

Written by Mohamed Halouani and Abir Kharmachi for a course at ENSIM (Le Mans), 2025. Reworked in December 2026 with the help of Claude.
