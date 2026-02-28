# StarWaves Adventures - 플러그인

Minecraft **1.21.8** Paper 서버용 커스텀 발전 과제 관리 플러그인입니다.

> **StarWaves Adventures 데이터팩**과 함께 사용해야 합니다.

---

## 기능

- 플레이어 머리 블록 우클릭 → 발전 과제 criteria 자동 부여
- 두 플레이어가 동시에 망원경 소지 시 발전 과제 완료
- 책 서명 시 발전 과제 완료
- 발전 과제 완료 시 **경험치 / 아이템 / 콘솔 명령어 보상** 지급
- 관리자 명령어로 머리 위치 등록/제거

---

## 발전 과제 목록

| ID | 제목 | 트리거 |
|----|------|--------|
| `starwaves:funya_head` | 푹냐인가? | 등록된 머리 5개 클릭 |
| `starwaves:maraeng_head` | 떡국인가? | 등록된 머리 5개 클릭 |
| `starwaves:slippeo_head` | 슬리뻐님 맞나? | 등록된 머리 1개 클릭 |
| `starwaves:telescope_look` | 여긴 어디? 나는 누구? | 망원경 2인 동시 소지 |
| `starwaves:jail_crime` | 당신! 죄명이 뭐야! | 책 서명 |

---

## 명령어

권한: `starwaves.admin` (기본값: OP)

| 명령어 | 설명 |
|--------|------|
| `/starwaves register <발전과제_id> <기준_id>` | 바라보는 플레이어 머리 등록 (5블록 이내) |
| `/starwaves list` | 등록된 머리 목록 확인 |
| `/starwaves remove [번호]` | 번호 또는 바라보는 위치로 등록 제거 |
| `/starwaves reload` | config.yml 재로드 |

### 사용 예시

```
# 머리를 바라보고 실행
/starwaves register starwaves:funya_head find_head_1
/starwaves register starwaves:funya_head find_head_2

# 목록 확인
/starwaves list

# 번호로 제거
/starwaves remove 1
```

---

## 보상 설정 (config.yml)

```yaml
rewards:
  "starwaves:funya_head":
    experience: 50          # 지급할 경험치 (0 = 미지급)
    items:
      - material: PAPER
        amount: 1
        display_name: "&6토끼 코인"
        custom_model_data: 101
    commands:
      - "give {player} diamond 1"   # {player} = 플레이어 이름으로 치환
```

---

## 파일 구조

```
StarWavesAdv/
├── pom.xml
├── README.md
└── src/main/
    ├── java/me/starwaves/
    │   ├── StarWavesPlugin.java       # 메인 클래스
    │   ├── RewardManager.java         # 보상 처리
    │   ├── commands/
    │   │   └── StarWavesCommand.java  # 명령어 + 탭 자동완성
    │   ├── listeners/
    │   │   ├── HeadListener.java      # 머리 클릭 감지
    │   │   └── BookListener.java      # 책 서명 감지
    │   └── tasks/
    │       └── TelescopeTask.java     # 망원경 주기 감지
    └── resources/
        ├── plugin.yml
        └── config.yml
```

---

## 설치 방법

1. Maven으로 빌드: `mvn package`
2. `target/StarWavesAdv-1.0.0.jar`를 서버 `plugins/` 폴더에 복사
3. **StarWaves Adventures 데이터팩**도 함께 설치 필요
4. 서버 재시작 후 `config.yml`에서 보상 설정

---

## 의존성

- Java: 21+
- Paper API: 1.21.4+
- 데이터팩: StarWaves Adventures

---

## 라이선스

[![CC BY-NC-ND 4.0](https://licensebuttons.net/l/by-nc-nd/4.0/88x31.png)](https://creativecommons.org/licenses/by-nc-nd/4.0/)

이 프로젝트는 [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/) 라이선스를 따릅니다.

- **저작자표시**: 출처를 반드시 밝혀야 합니다.
- **비영리**: 상업적 목적으로 사용할 수 없습니다.
- **변경금지**: 수정 및 2차 저작물 배포가 금지됩니다.

Copyright (c) 2025-2026 StarWaves
