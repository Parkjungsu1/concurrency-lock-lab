"""
동시성(싱크 안 맞음) 테스트.

하나의 상품(id=1)에 대해 수량 변경 API 를 동시에 여러 번 호출해서
락 전략별 동작 차이를 본다. 시작 재고 세팅과 최종 재고 검증까지 파이썬이 한다.

    python test.py 1   # 락 없음   → 갱신 손실(lost update) 발생
    python test.py 2   # 비관적 락 → 순차 처리되어 정상
    python test.py 3   # 낙관적 락 → 충돌 요청은 500, 성공분만 반영

사전 준비: Spring 앱 실행(localhost:8080), MySQL 실행.
"""
import sys
import time
from collections import Counter
from concurrent.futures import ThreadPoolExecutor

import pymysql
import requests

# ---- 설정 ----------------------------------------------------------------
BASE_URL = "http://localhost:8080/api"
DB = dict(host="localhost", port=3306, user="root", password="1234", database="test")
PRODUCT_ID = 1
INITIAL_QUANTITY = 100   # 시작 재고
REQUESTS = 100           # 동시에 보낼 요청 수
NUMBER = 1               # 요청 1건당 수량 변화 (+1 증가, -1 감소)
# -------------------------------------------------------------------------

NAMES = {"1": "락 없음", "2": "비관적 락", "3": "낙관적 락"}


def db_execute(sql, params=None, fetch=False):
    conn = pymysql.connect(**DB, autocommit=True)
    try:
        with conn.cursor() as cur:
            cur.execute(sql, params)
            return cur.fetchone() if fetch else None
    finally:
        conn.close()


def reset(table):
    # ddl-auto: create 라 테이블이 비어 있을 수 있으므로 없으면 insert, 있으면 update.
    # test3 은 낙관적 락용 version 컬럼이 있다.
    if table == "test3":
        db_execute(
            f"INSERT INTO {table} (id, quantity, version) VALUES (%s, %s, 0) "
            f"ON DUPLICATE KEY UPDATE quantity = %s, version = 0",
            (PRODUCT_ID, INITIAL_QUANTITY, INITIAL_QUANTITY),
        )
    else:
        db_execute(
            f"INSERT INTO {table} (id, quantity) VALUES (%s, %s) "
            f"ON DUPLICATE KEY UPDATE quantity = %s",
            (PRODUCT_ID, INITIAL_QUANTITY, INITIAL_QUANTITY),
        )


def remaining(table):
    row = db_execute(f"SELECT quantity FROM {table} WHERE id = %s", (PRODUCT_ID,), fetch=True)
    return row[0] if row else None


def call(test_no):
    try:
        res = requests.post(f"{BASE_URL}/test/{test_no}",
                            json={"id": PRODUCT_ID, "number": NUMBER}, timeout=60)
        return res.status_code
    except requests.RequestException as e:
        return type(e).__name__


def main():
    test_no = sys.argv[1] if len(sys.argv) > 1 else "1"
    name = NAMES.get(test_no, "?")
    table = f"test{test_no}"

    print(f"=== [{name}] /test/{test_no} 동시성 테스트 ===")
    print(f"시작 재고 {INITIAL_QUANTITY}, 요청 {REQUESTS}건 동시 전송, 건당 {NUMBER:+d}\n")

    reset(table)

    start = time.time()
    with ThreadPoolExecutor(max_workers=REQUESTS) as pool:
        codes = list(pool.map(lambda _: call(test_no), range(REQUESTS)))
    elapsed = time.time() - start

    dist = dict(Counter(map(str, codes)))
    ok = sum(1 for c in codes if c == 200)
    final = remaining(table)
    expected = INITIAL_QUANTITY + ok * NUMBER   # 성공한 요청만 반영되는 게 정상
    mark = "✅ 싱크 정상" if final == expected else "❌ 싱크 안 맞음(갱신 손실)"

    print(f"성공 {ok} / 실패 {REQUESTS - ok}  (소요 {elapsed:.2f}초)")
    print(f"응답 코드 분포: {dist}")
    print(f"최종 재고 {final} (기대 {expected} = {INITIAL_QUANTITY} + {ok} x {NUMBER})")
    print(mark)


if __name__ == "__main__":
    main()
