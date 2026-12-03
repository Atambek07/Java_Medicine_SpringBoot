# Фронтенд для API ЛР 8 («Аптека»)

Независимый SPA на **React 19 + Vite + TypeScript** для веб-API аптеки (Spring Boot, `http://localhost:8080`).

## Стек

| Пакет | Версия | Назначение |
|-------|--------|------------|
| react | ^19.3.1 | UI |
| react-dom | ^19.3.1 | Рендеринг в браузер |
| typescript | ~5.8.0 | Проверка типов |
| vite | ^6.4.0 | Сборка и dev-сервер |
| @vitejs/plugin-react | ^4.7.0 | Плагин React для Vite |
| @types/react | ^19.3.3 | Типы React |
| @types/react-dom | ^19.3.0 | Типы React DOM |

UI-библиотеки не используются. Все стили — свои (`src/styles.css`, CSS-переменные).

## Структура

```
lab/frontend/
├── package.json, package-lock.json, tsconfig.json, tsconfig.node.json, vite.config.ts
├── index.html, .gitignore, .env.example
├── public/favicon.svg
├── src/main.tsx, App.tsx, vite-env.d.ts, types.ts, styles.css
├── src/api/client.ts        # fetch-обёртка request<T>, класс ApiError
├── src/api/medicines.ts     # клиент API лекарств
├── src/hooks/usePharmacy.ts # состояние, поиск с дебаунсом, действия
├── src/components/*         # все компоненты интерфейса
├── src/utils/format.ts      # форматирование денег/количества/рецепта
├── docs/FRONTEND_GUIDE.md   # архитектура, поток данных, карта API, ошибки
├── screenshots/README.md    # какие скриншоты сделать
└── README.md                # этот файл
```

## Запуск

Нужны два терминала.

### Терминал 1 — бэкенд (Spring Boot)

В папке `lab/lr8` собрать и запустить сервер на `http://localhost:8080`:

```bash
cd /home/atambek/Workspace/02_UNIVERSITY_LABS/01_Java_Course/JAVA/p5/lab/lr8
./mvnw spring-boot:run   # или mvn spring-boot:run
```

Проверить: `http://localhost:8080/hello` должен вернуть текст.

CORS на бэкенде не менять — фронтенд ходит через Vite-прокси.

### Терминал 2 — фронтенд

```bash
cd /home/atambek/Workspace/02_UNIVERSITY_LABS/01_Java_Course/JAVA/p5/lab/frontend
npm install
npm run dev        # http://localhost:5173
```

Открыть `http://localhost:5173`. Прокси `/api` → `http://localhost:8080` уже настроен в `vite.config.ts`.

### Переменные окружения

Создать `.env` по `.env.example`:

```bash
cp .env.example .env
# VITE_API_BASE_URL=/api   (по умолчанию /api, через прокси на бэкенд)
```

## Проверка (без постоянного dev-сервера)

```bash
npm install
npm run typecheck   # tsc --noEmit — должно быть 0 ошибок
npm run build       # tsc --noEmit && vite build — exit 0, появляется dist/
```

После проверки(dev-сервер) убить процесс `vite` / `npm run dev`, если запускали.

## Порты

| Сервис | Порт | Назначение |
|--------|------|------------|
| Бэкенд (Spring Boot) | 8080 | API, Swagger UI по `/swagger-ui.html` |
| Фронтенд (Vite) | 5173 | SPA, прокси `/api` → `8080` |

## Troubleshooting

- **«Сервер недоступен. Запустите Spring Boot на http://localhost:8080»** — бэкенд не запущен или не отвечает на `/hello`. Запустите `lab/lr8`.
- **404 на `/api/medicines`** — проверьте, что бэкенд слушает 8080, и что Vite-прокси активен (перезапустите `npm run dev` после правок `vite.config.ts`).
- **Ошибка CORS** — не меняйте CORS на бэкенде; запросы идут через тот же источник (прокси).
- **typecheck ругается на непUsed переменные** — уберите неиспользуемые импорты/переменные (`strict` + `noUnusedLocals`).
