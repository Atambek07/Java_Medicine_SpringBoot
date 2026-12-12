# Скриншоты для защиты ЛР 10

Сервер `lab/lr10` на `http://localhost:8080`, коллекция `collection/Postman_Collection_LR10_Apteka.json`.

| № | Файл | Что видно |
|---|---|---|
| 1 | `01_pharmacies.png` | `GET /pharmacies` → 200, три аптеки |
| 2 | `02_relation.png` | `GET /pharmacies/1/medicines` → 200, лекарства 1, 2, 3 |
| 3 | `03_relation_empty.png` | `GET /pharmacies/3/medicines` → 200, `[]` |
| 4 | `04_relation_404.png` | `GET /pharmacies/9/medicines` → 404 с сообщением |
| 5 | `05_post_pharmacy.png` | `POST /pharmacies` → 201, аптека id 4 |
| 6 | `06_post_medicine_400.png` | `POST /medicines`, `pharmacyId: 9` → 400 «Аптека с id 9 не найдена» |
| 7 | `07_post_medicine_201.png` | `POST /medicines`, `pharmacyId: 4` → 201, `"pharmacy": "Аптека Плюс"` |
| 8 | `08_runner.png` | Collection Runner, папки «ЛР 6»–«ЛР 10»: все тесты PASS |
| 9 | `09_frontend.png` | Веб-интерфейс `lab/frontend` |

## Релиз: сайт на `http://localhost:8080/` (`java -jar target/pharmacy-1.0.0.jar`)

| Файл | Что видно |
|---|---|
| `release_01_main.jpg` | главная: 5 лекарств, 3 аптеки, сумма склада 19 450 сом |
| `release_02_add_medicine.jpg` | новая аптека «Тест Аптека» и добавленный в неё «Цитрамон» |
| `release_03_sell.jpg` | продажа 5 уп.: остаток 40 → 35 |
| `release_04_sell_error.jpg` | продажа 999 уп. → 400, текст ошибки сервера в диалоге |
| `release_05_filter.jpg` | фильтр по производителю «Фармак»: 2 из 5 |
