## 실행 방법

### 0. 준비
- MySQL이 실행 중이고 `test` 데이터베이스가 있어야 합니다.
- `api/lock_test/src/main/resources/application.yml`의 접속 정보를 환경에 맞게 수정합니다.

### 1. 스프링 실행
```bash
cd api/lock_test
./gradlew bootRun
```
(IntelliJ에서 `LockTestApplication`을 실행해도 됩니다.)

### 2. 초기 데이터
별도로 넣을 필요 없습니다. `test.py`가 실행마다 대상 테이블(`test1`/`test2`/`test3`)의
`id=1` 행을 시작 재고로 자동 초기화합니다. (`ddl-auto: create`라 앱을 실행할 때마다
테이블이 새로 만들어지는 것도 스크립트가 알아서 처리합니다.)

### 3. 동시 요청 보내기
```bash
pip install -r requirements.txt
python test.py 1   # 락 없음   → 갱신 손실(lost update) 발생
python test.py 2   # 비관적 락 → 순차 처리되어 정상
python test.py 3   # 낙관적 락 → 충돌 요청은 500, 성공분만 반영
```
스크립트가 재고를 100으로 초기화하고, 같은 상품(`id=1`)에 동시 요청 100개를 보낸 뒤
최종 재고를 기대값과 비교해 출력합니다.

```
=== [락 없음] /test/1 동시성 테스트 ===
시작 재고 100, 요청 100건 동시 전송, 건당 +1

성공 100 / 실패 0  (소요 0.08초)
응답 코드 분포: {'200': 100}
최종 재고 113 (기대 200 = 100 + 100 x 1)
❌ 싱크 안 맞음(갱신 손실)
```
[블로그 글 보기](https://kkero.tistory.com/6)
