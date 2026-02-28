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
| `starwaves:slippeo_head` | 슬리뻐님 맞나? | 등록된 NPC 3개 클릭 |
| `starwaves:telescope_look` | 여긴 어디? 나는 누구? | 망원경 2인 동시 줌 (우클릭 유지) |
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

### Citizens NPC 관련

| 명령어 | 설명 |
|--------|------|
| `/starwavesadv registernpc <npc_id> <발전과제_id> <기준_id>` | NPC ID를 발전 과제에 등록 |
| `/starwavesadv listnpc` | 등록된 NPC 목록 확인 |
| `/starwavesadv removenpc <번호>` | 번호로 NPC 등록 제거 |

### 기타

| 명령어 | 설명 |
|--------|------|
| `/starwavesadv rewardedit` | 보상 GUI 열기 |
| `/starwavesadv reload` | config.yml 재로드 |

### 사용 예시

```
# 머리를 바라보고 실행
/starwavesadv register starwaves:funya_head find_head_1
/starwavesadv register starwaves:funya_head find_head_2

# 죄명 블록 등록 (어떤 블록이든 가능)
/starwavesadv registercrime starwaves:jail_crime sign_the_book

# NPC 등록 (slippeo_head는 NPC 3개를 각각 등록)
/starwavesadv registernpc 1 starwaves:slippeo_head find_skin_1
/starwavesadv registernpc 2 starwaves:slippeo_head find_skin_2
/starwavesadv registernpc 3 starwaves:slippeo_head find_skin_3

# 목록 확인
/starwavesadv list
/starwavesadv listcrime
/starwavesadv listnpc

# 번호로 제거
/starwavesadv remove 1
/starwavesadv removecrime 1
/starwavesadv removenpc 1
```

---

## Citizens NPC 명령어

> Citizens 플러그인이 설치된 경우에만 사용 가능합니다.

### NPC 생성 · 관리

| 명령어 | 설명 |
|--------|------|
| `/npc create <이름>` | NPC 생성 (현재 위치에 스폰) |
| `/npc create <이름> --type <종류>` | 특정 타입으로 NPC 생성 (기본값: PLAYER) |
| `/npc remove` | 선택된 NPC 제거 |
| `/npc select` | 가장 가까운 NPC 선택 |
| `/npc id` | 선택된 NPC의 ID 확인 |
| `/npc list` | 모든 NPC 목록 |
| `/npc tp` | 선택된 NPC 위치로 텔레포트 |
| `/npc tphere` | 선택된 NPC를 내 위치로 이동 |

### NPC 외형 설정

| 명령어 | 설명 |
|--------|------|
| `/npc rename <이름>` | NPC 이름 변경 |
| `/npc skin <플레이어명>` | NPC 스킨을 특정 플레이어로 설정 |
| `/npc look` | NPC가 플레이어를 바라보게 설정 |

### StarWavesAdv 연동 순서

```
1. NPC 생성
   /npc create 슬리뻐님
   /npc skin SlippeO       ← 슬리뻐님 Minecraft 아이디

2. NPC ID 확인
   /npc id                 ← 예: ID = 3

3. StarWavesAdv에 등록 (NPC 3개 각각 등록)
   /starwavesadv registernpc 3 starwaves:slippeo_head find_skin_1
   /starwavesadv registernpc 4 starwaves:slippeo_head find_skin_2
   /starwavesadv registernpc 5 starwaves:slippeo_head find_skin_3

4. 플레이어가 NPC 3개 우클릭 → 발전 과제 완료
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
  npc_found: "&6[StarWaves] &eNPC를 발견했습니다! &7({current}/{total})"
  npc_already_found: "&a이미 찾은 NPC입니다!"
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
    │   │   ├── NpcListener.java          # Citizens NPC 우클릭 감지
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

Copyright (c) 2025-2026 GGUNOBO
