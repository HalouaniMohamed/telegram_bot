# Telegram bot with Spring Boot

A Telegram bot in French that tells jokes, gives the weather and suggests films. Built with Java 17 and Spring Boot by Mohamed Halouani and Abir Kharmachi, for a course at ENSIM (Le Mans), 2025.

## What it understands

| Message | Answer |
|---|---|
| `blague`, `bonne blague`, `blague nulle` | A joke, chosen by its rating |
| `ajoute blague \| title \| text \| rating` | Adds a joke |
| `modifie blague \| id \| title \| text \| rating` | Changes a joke |
| `supprime blague 3` | Deletes a joke |
| `meteo Paris`, `meteo Lyon demain` | The weather, with a forecast on request |
| `film`, then a word such as `action` | Up to three films |

## How it works

The bot asks Telegram for new messages every 3 seconds. For each message, it calls its own REST API (`/joke`, `/weather`, `/omdb`), which calls OpenWeather and OMDb. The REST API refuses each call without the right token.

## Run it

You need Docker, a token from [BotFather](https://t.me/BotFather), and free keys from OpenWeather and OMDb.

```bash
cp .env.example .env    # then fill in the values
docker build -t telegram-bot .
docker run --env-file .env telegram-bot
```

## Test it

```bash
mvn test
```

## Limits

- The jokes are in memory, so a restart deletes the added ones.
- The weather works for ten French cities only.
