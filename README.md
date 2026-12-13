# Florelle

A small cozy gardening game that runs in the browser. Buy seeds, plant them in
your backyard, water them, wait for them to bloom, then sell the flowers to
expand your garden and unlock rarer ones.

![Garden screen](docs/garden.png)

## Features

- Accounts with sign up and log in (Spring Security, BCrypt passwords)
- 17 flowers in 5 rarities, each unlocked at a certain level
- Four growth stages: seed, sprout, bud and bloom. A plant needs water twice
  (once to sprout, once to grow a bud), so you have to come back to it
- Seed shop, harvest basket, flower album, levels and XP
- Garden expansion from 6 up to 12 plots
- No dead ends: a player with no coins, seeds or flowers can ask a neighbor
  for a few free seeds
- All game state is saved in MySQL, and growth is calculated on the server
  from timestamps, so it keeps growing while you are away

## Tech stack

| Part      | Technology                                   |
|-----------|----------------------------------------------|
| Backend   | Java 21, Spring Boot, Spring Data JPA        |
| Security  | Spring Security (form login, CSRF)           |
| Database  | MySQL 8 (H2 in MySQL mode for tests)         |
| Frontend  | Plain HTML, CSS and JavaScript, pixel art made from SVG |
| Tests     | JUnit 5, Spring Boot Test                    |

No frontend framework or build step: the files in `src/main/resources/static`
are served as they are.

## Project structure

```
src/main/java/com/florelle
├── config/        SecurityConfig: login, logout, which pages are public
├── controller/    REST endpoints (/api/...)
├── model/         JPA entities: Player, GardenPlant, Flower, GrowthStage
├── repository/    Spring Data repositories
└── service/       Game rules: planting, watering, harvesting, shop

src/main/resources
├── data.sql       The flower catalog (loaded on every start-up)
└── static/
    ├── index.html     Title screen (log in / sign up)
    ├── garden.html    The game screen
    ├── css/           base.css, title.css, garden.css
    ├── js/            api.js (fetch helper), art.js (flower drawings),
    │                  pixel.js (turns the drawings into pixel art), garden.js (game logic)
    └── images/        backyard-pixel.png (the background) and cursors
```

## How the art works

There are no image files for the flowers. `art.js` draws every flower as SVG
from three columns in the `flowers` table (`shape`, `petal_color`,
`center_color`), and `pixel.js` draws that SVG onto a tiny canvas, removes the
soft edges and adds an outline, which turns it into pixel art. Adding a new
flower only needs a new row in `data.sql`.

Font: [Jersey 10](https://fonts.google.com/specimen/Jersey+10) (SIL Open Font License).

## Running it locally

1. Create the database and a user in MySQL:

   ```sql
   CREATE DATABASE florelle_multi;
   CREATE USER 'florelle_user'@'localhost' IDENTIFIED BY 'choose-a-password';
   GRANT ALL PRIVILEGES ON florelle_multi.* TO 'florelle_user'@'localhost';
   ```

2. Start the app with the database password as an environment variable:

   ```bash
   DB_PASSWORD=choose-a-password ./mvnw spring-boot:run
   ```

   Hibernate creates the tables and `data.sql` fills the flower catalog.

3. Open <http://localhost:8080> and create a gardener.

Run the tests with `./mvnw test`. They use an in-memory H2 database, so MySQL
is not needed for them.

## Deploying online

The repository has a `Dockerfile`, so it runs on any host that builds Docker
images. The free setup I use:

- **App:** [Render](https://render.com) free web service (Docker). It sleeps
  after 15 minutes without visitors, so the first visit can take about a minute.
- **Database:** [TiDB Cloud Starter](https://tidbcloud.com), a free MySQL
  compatible database.

Environment variables on the host:

| Name          | Example                                                               |
|---------------|-----------------------------------------------------------------------|
| `DB_URL`      | `jdbc:mysql://<host>:4000/florelle?sslMode=VERIFY_IDENTITY`           |
| `DB_USERNAME` | `<prefix>.root`                                                       |
| `DB_PASSWORD` | the database password                                                 |

`PORT` is set by the host. Tables and the flower catalog are created on the
first start.

## API

All endpoints except register and csrf need a logged-in session.

| Method | Path                               | What it does                  |
|--------|------------------------------------|-------------------------------|
| POST   | `/api/auth/register`               | Create an account             |
| GET    | `/api/auth/csrf`                   | CSRF token for POST requests  |
| GET    | `/api/flowers`                     | Flower catalog                |
| GET    | `/api/player`                      | Coins, level, seeds, basket   |
| POST   | `/api/player/buy/{flowerId}`       | Buy a seed                    |
| POST   | `/api/player/sell/{flowerId}`      | Sell a harvested flower       |
| POST   | `/api/player/upgrade-garden`       | Open two more plots           |
| GET    | `/api/garden`                      | Plants with stage and timers  |
| POST   | `/api/garden/plant/{flowerId}?slotIndex=n` | Plant a seed          |
| POST   | `/api/garden/water/{plantId}`      | Water a thirsty plant         |
| POST   | `/api/garden/harvest/{plantId}`    | Harvest a blooming plant      |
| POST   | `/api/garden/dig/{plantId}`        | Remove a plant                |
| POST   | `/api/garden/neighbor-seeds`       | Free seeds when you are stuck |

## Ideas for later

- Visit a friend's garden and leave them a gift
- Daily weather that changes growth speed
- Deploying it online so it can be played without installing anything
