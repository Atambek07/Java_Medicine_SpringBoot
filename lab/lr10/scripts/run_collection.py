#!/usr/bin/env python3
"""Прогон коллекции Postman на живом сервере без Postman и без зависимостей.

Запросы выполняются по порядку (как Collection Runner); для каждого
сверяются код ответа из теста pm.response.to.have.status(N) и текст
{"error": "…"}, если тест его проверяет. Переменные (newId, pharmacyId,
linkedId) берутся из ответов, как в Postman.

Запуск (сервер должен быть только что запущен):
    python3 scripts/run_collection.py                       # http://localhost:8080
    python3 scripts/run_collection.py http://localhost:8081
"""
import json
import pathlib
import re
import sys
import urllib.error
import urllib.parse
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
COLLECTION = next((ROOT / "collection").glob("Postman_Collection_*.json"))
BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"


def main() -> int:
    col = json.loads(COLLECTION.read_text(encoding="utf-8"))
    variables = {"baseUrl": BASE.rstrip("/")}

    def sub(s: str) -> str:
        return re.sub(r"\{\{(\w+)\}\}", lambda m: str(variables.get(m.group(1), "")), s)

    total = fails = 0
    for folder in col["item"]:
        print(f"\n{folder['name']}")
        for item in folder["item"]:
            r = item["request"]
            url = urllib.parse.quote(sub(r["url"]["raw"]), safe=":/?=&%")
            body = sub(r["body"]["raw"]).encode() if "body" in r else None
            headers = {"Content-Type": "application/json"} if body else {}
            req = urllib.request.Request(url, data=body, method=r["method"], headers=headers)
            try:
                with urllib.request.urlopen(req, timeout=5) as resp:
                    code, text = resp.status, resp.read().decode()
            except urllib.error.HTTPError as e:
                code, text = e.code, e.read().decode()
            except (urllib.error.URLError, OSError) as e:
                print(f"  Сервер {BASE} недоступен: {getattr(e, 'reason', e)}")
                return 2

            script = "\n".join(item["event"][0]["script"]["exec"])
            want = int(re.search(r"have\.status\((\d+)\)", script).group(1))
            problem = "" if code == want else f"код {code}, ожидался {want}"
            data = json.loads(text) if text.startswith(("{", "[")) else None
            for expected in re.findall(r'\.error\)\.to\.(?:eql|include)\((".*?")\)', script):
                actual = data.get("error", "") if isinstance(data, dict) else ""
                if json.loads(expected) not in actual:
                    problem = problem or f"сообщение «{actual}»"
            for var, key in re.findall(
                    r'collectionVariables\.set\("(\w+)", pm\.response\.json\(\)\.(\w+)\)', script):
                if isinstance(data, dict) and key in data:
                    variables[var] = data[key]

            total += 1
            fails += bool(problem)
            print(f"  {'PASS' if not problem else 'FAIL'}  {item['name']}  [{code}] {problem}")

    print(f"\nИтого: {total - fails}/{total} PASS")
    return 1 if fails else 0


if __name__ == "__main__":
    sys.exit(main())
