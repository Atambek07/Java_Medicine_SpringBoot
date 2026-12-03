# Скриншоты для защиты ЛР 8

Скриншоты делаются после запуска сервера `lab/lr8` на `http://localhost:8080`.
Сохраняйте файлы в эту папку с именами из таблицы — так проще отвечать на защите.

| № | Файл | Что должно быть видно |
|---|---|---|
| 1 | `01_intellij_start.png` | Консоль IntelliJ: `Tomcat started on port 8080`, приложение запущено без ошибок |
| 2 | `02_postman_folders.png` | Коллекция «ЛР 8. Аптека API» с папками «ЛР 6 — GET», «ЛР 7 — POST/PUT/DELETE», «ЛР 8 — сервис и правила» |
| 3 | `03_stats_before.png` | `GET /medicines/stats` → `19450.0` на свежем сервере |
| 4 | `04_count_before.png` | `GET /medicines/count` → `5` |
| 5 | `05_post_invalid_400.png` | `POST /medicines` с `"name": ""` → **400 Bad Request**, тело пустое |
| 6 | `06_put_invalid_400.png` | `PUT /medicines/2` с `"price": -5` → **400 Bad Request** |
| 7 | `07_put_after_invalid.png` | `GET /medicines/2` после неверного PUT: `price` остался `60.0` |
| 8 | `08_sell_success.png` | `POST /medicines/1/sell?count=10` → **200 OK**, `"quantity": 80` |
| 9 | `09_stats_after.png` | `GET /medicines/stats` после продажи → `19000.0` |
| 10 | `10_count_after.png` | `GET /medicines/count` после продажи → `5` |
| 11 | `11_sell_not_enough_400.png` | `POST /medicines/1/sell?count=1000` → **400 Bad Request** |
| 12 | `12_sell_count_zero_400.png` | `POST /medicines/1/sell?count=0` → **400 Bad Request** |
| 13 | `13_sell_not_found_404.png` | `POST /medicines/999/sell?count=1` → **404 Not Found** |
| 14 | `14_sell_without_count_400.png` | `POST /medicines/1/sell` без параметра → **400 Bad Request** |
| 15 | `15_delete_204.png` | `DELETE /medicines/6` → **204 No Content** |
| 16 | `16_delete_repeat_404.png` | Повторный `DELETE /medicines/6` → **404 Not Found** |
| 17 | `17_swagger_sell.png` | Swagger UI: развернут `POST /medicines/{id}/sell`, видны параметры `id`, `count` и ответы 200/400/404 |
| 18 | `18_smoke_test_pass.png` | Терминал: `./scripts/smoke_test.sh` завершился строкой `РЕЗУЛЬТАТ: PASS` |

## Рекомендации

- В Postman включайте панель ответа с кодом и телом; для 400/404 тело пустое —
  должен быть виден именно код.
- Для запросов sell показывайте вкладку **Params** с `count`, а для POST/PUT —
  вкладку **Body → raw → JSON**.
- Скриншоты 3–4 и 9–10 делайте в одной сессии без промежуточных sell, иначе
  значения статистики будут другими.
- Перед скриншотом 18 сервер должен быть запущен на том адресе, который
  передан скрипту (по умолчанию `http://localhost:8080`).
