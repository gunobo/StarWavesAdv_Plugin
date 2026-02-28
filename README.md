# StarWaves Adventures - 플러그인

Minecraft **1.21.8** Paper 서버용 커스텀 발전 과제 관리 플러그인입니다.

> **StarWaves Adventures 데이터팩**과 함께 사용해야 합니다.

---

## 기능

- 플레이어 머리 블록 우클릭 → 발전 과제 criteria 자동 부여
- 두 플레이어가 동시에 망원경 소지 시 발전 과제 완료
- 특정 블록 우클릭 → 채팅 입력 → 전서버 죄명 발표 → 발전 과제 완료
- 발전 과제 완료 시 **경험치 / 아이템 / 콘솔 명령어 보상** 자동 지급 (`PlayerAdvancementDoneEvent`)
- GUI로 발전 과제별 보상 아이템 설정 가능
- 관리자 명령어로 머리·죄명 블록 위치 등록·제거

---

## 발전 과제 목록

| ID | 제목 | 트리거 |
|----|------|--------|
| `starwaves:funya_head` | 푹냐인가? | 등록된 머리 5개 클릭 |
| `starwaves:maraeng_head` | 떡국인가? | 등록된 머리 5개 클릭 |
| `starwaves:slippeo_head` | 슬리뻐님 맞나? | 등록된 머리 1개 클릭 |
| `starwaves:telescope_look` | 여긴 어디? 나는 누구? | 망원경 2인 동시 소지 |
| `starwaves:jail_crime` | 당신! 죄명이 뭐야! | 등록된 블록 우클릭 + 채팅 입력 |

---

## 명령어

권한: `starwaves.admin` (기본값: OP)

### 머리 블록 관련

| 명령어 | 설명 |
|--------|------|
| `/starwavesadv register <발전과제_id> <기준_id>` | 바라보는 플레이어 머리 블록 등록 (5블록 이내) |
| `/starwavesadv list` | 등록된 머리 목록 확인 |
| `/starwavesadv remove [번호]` | 번호 또는 바라보는 위치로 등록 제거 |

### 죄명 블록 관련

| 명령어 | 설명 |
|--------|------|
| `/starwavesadv registercrime <발전과제_id> <기준_id>` | 바라보는 블록을 죄명 입력 블록으로 등록 |
| `/starwavesadv listcrime` | 등록된 죄명 블록 목록 확인 |
| `/starwavesadv removecrime [번호]` | 번호 또는 바라보는 위치로 등록 제거 |

### 기타

| 명령어 | 설명 |
|--------|------|
| `/starwavesadv reload` | config.yml 재로드 |

### 사용 예시

```
# 머리를 바라보고 실행
/starwavesadv register starwaves:funya_head find_head_1
/starwavesadv register starwaves:funya_head find_head_2

# 죄명 블록 등록 (어떤 블록이든 가능)
/starwavesadv registercrime starwaves:jail_crime sign_the_book

# 목록 확인
/starwavesadv list
/starwavesadv listcrime

# 번호로 제거
/starwavesadv remove 1
/starwavesadv removecrime 1
```

---

## 죄명 발전 과제 동작 방식

```
[관리자] 블록을 바라보고 /starwavesadv registercrime 실행
            ↓
[플레이어] 해당 블록 우클릭
            ↓
채팅창에 "너의 죄목은 무엇인가?" 표시
            ↓
플레이어가 채팅으로 죄목 입력
            ↓
전서버에 "[StarWaves] 플레이어명의 죄목: (내용)" 발표
발전 과제 완료 + 보상 자동 지급
```

---

## 보상 설정 (config.yml)

발전 과제 완료 시 `PlayerAdvancementDoneEvent`를 통해 자동으로 보상이 지급됩니다.

```yaml
rewards:
  "starwaves:jail_crime":
    experience: 30          # 지급할 경험치 (0 = 미지급)
    items:
      - material: PAPER
        amount: 1
        display_name: "&d스트리머 초대권"
        custom_model_data: 104
    commands:
      - "give {player} diamond 1"   # {player} = 플레이어 이름으로 치환
```

---

## 메시지 설정 (config.yml)

```yaml
messages:
  already_found: "&a이미 찾은 머리입니다!"
  head_found: "&6[StarWaves] &e머리를 발견했습니다! &7({current}/{total})"
  telescope_complete: "&6[StarWaves] &e서로 망원경으로 바라봤습니다!"
  crime_prompt: "&6[StarWaves] &e너의 죄목은 무엇인가? &7(채팅으로 입력)"
  crime_announce: "&6[StarWaves] &f{player}&e의 죄목: &f{crime}"
  crime_complete: "&6[StarWaves] &e죄명을 고백했습니다!"
  crime_already_done: "&a이미 죄명을 고백했습니다!"
  reward_given: "&6[StarWaves] &a보상을 받았습니다!"
```

---

## 파일 구조

```
StarWavesAdv/
├── pom.xml
├── README.md
├── LICENSE
└── src/main/
    ├── java/me/starwaves/
    │   ├── StarWavesPlugin.java          # 메인 클래스
    │   ├── RewardManager.java            # 보상 처리 (경험치·아이템·명령어)
    │   ├── commands/
    │   │   └── StarWavesCommand.java     # 명령어 + 탭 자동완성
    │   ├── listeners/
    │   │   ├── HeadListener.java         # 머리 블록 클릭 감지
    │   │   ├── CrimeListener.java        # 죄명 블록 클릭 + 채팅 입력 감지
    │   │   ├── AchievementListener.java  # 발전 과제 완료 이벤트 → 보상 연동
    │   │   └── RewardGuiListener.java    # 보상 GUI 처리
    │   └── tasks/
    │       └── TelescopeTask.java        # 망원경 주기 감지 (1초마다)
    └── resources/
        ├── plugin.yml
        └── config.yml
```

---

## 설치 방법

1. Maven으로 빌드: `mvn package`
2. `target/StarWavesAdv.jar`를 서버 `plugins/` 폴더에 복사
3. **StarWaves Adventures 데이터팩**도 함께 설치 필요
4. 서버 재시작 후 `config.yml`에서 보상 및 메시지 설정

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
