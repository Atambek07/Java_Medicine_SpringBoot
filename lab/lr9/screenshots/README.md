# Скриншоты для защиты ЛР 9

Сервер `lab/lr9` на `http://localhost:8080`, коллекция `collection/Postman_Collection_LR9_Apteka.json`.

| № | Файл | Что видно |
|---|---|---|
| 1 | `01_list_short.png` | `GET /medicines` → 200, только `id`, `name`, `price` |
| 2 | `02_details.png` | `GET /medicines/2` → 200, все поля и `totalValue: 3000.0` |
| 3 | `03_not_found.png` | `GET /medicines/10` → 404, `{"error": "Лекарство с id 10 не найдено"}` |
| 4 | `04_post_400_name.png` | `POST` с `"name": ""` → 400 с сообщением |
| 5 | `05_post_400_price.png` | `POST` с `"price": -5` → 400 с сообщением |
| 6 | `06_sell_400.png` | `POST /medicines/4/sell?count=500` → 400, «Лекарства не хватает…» |
| 7 | `07_stats_object.png` | `GET /medicines/stats` → `{"totalStockValue": 19450.0}` |
| 8 | `08_runner.png` | Collection Runner: все тесты PASS |
