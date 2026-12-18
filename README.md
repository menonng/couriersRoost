# Courier's Roost

모든 채팅이 즉시 전달되지 않는다. 전서구(닭)가 수신자에게 실제로 날아가고, 도착했을 때 메시지가 배달된다. 거리가 곧 지연 시간이다.

서버 사이드 전용 모드다. 접속자는 모드를 설치할 필요가 없고, 리소스팩도 필요 없다.

Fabric과 Forge를 모두 지원한다.

느린 메시징이라는 발상은 Roost 앱에서 따왔다. 이 프로젝트는 비공식이며 Roost와 제휴하거나 승인받은 관계가 아니다.

---

## 요구사항

| 항목 | 버전 |
| --- | --- |
| Minecraft | 아래 "지원 버전" 표의 전용 서버 |
| 로더 | Fabric(+ Fabric API) 또는 Forge |
| Fabric Loader | 26.x: 0.19.3 이상, 1.21.x: 0.16.0 이상, 1.20.x: 0.15.0 이상 |
| Java | 26.x: 25, 1.21.x: 21, 1.20.x: 17 이상 |

Minecraft 버전마다 요구하는 Java가 다르다. 26.x는 Java 21로 뜨지 않는다. 아래 설명에서 `<버전>`은 지원 버전 중 하나로 바꿔 읽는다.

---

## 서버 설치

### 1. 서버 폴더를 만든다

```
mkdir courier-server
cd courier-server
```

### 2. Fabric 서버 런처를 받는다

```
https://meta.fabricmc.net/v2/versions/loader/<버전>/0.19.5/1.1.2/server/jar
```

받은 파일을 `fabric-server-launch.jar`로 저장한다. 이 런처는 첫 실행 때 바닐라 서버 jar와 라이브러리를 알아서 받는다.

### 3. mods 폴더에 jar 두 개를 넣는다

```
courier-server/
  mods/
    fabric-api-<버전에 맞는 것>.jar
    courierpost-fabric-1.0.1+<버전>.jar
```

- Fabric API: https://modrinth.com/mod/fabric-api 에서 서버와 같은 버전용을 받는다
- courierpost: Modrinth 또는 직접 빌드한 `dist/`의 jar

버전을 섞으면 Fabric이 로드를 거부한다.

Forge 서버라면 Forge 인스톨러로 서버를 설치(`--installServer`)한 뒤 `mods/`에 `courierpost-forge-1.0.1+<버전>.jar` 하나만 넣으면 된다. Fabric API는 필요 없다.

### 4. EULA에 동의한다

첫 실행 후 생성되는 `eula.txt`를 열어 `eula=true`로 바꾼다. Minecraft EULA에 동의한다는 뜻이므로 내용을 확인하고 직접 바꿀 것.

### 5. 실행한다

```
java -Xms2G -Xmx4G -jar fabric-server-launch.jar nogui
```

기본 `java`가 위 표의 요구 버전보다 낮으면 경로를 직접 지정한다.

```
"C:\Program Files\Eclipse Adoptium\jdk-25\bin\java.exe" -Xms2G -Xmx4G -jar fabric-server-launch.jar nogui
```

기동 로그에 다음 줄이 보이면 정상이다.

```
[Courier's Roost] Restored 0 courier birds
```

### 6. 접속한다

서버와 같은 버전의 Minecraft 클라이언트로 접속한다. 같은 PC면 `localhost`다. 모드 설치는 필요 없다.

---

## 개발용 빠른 실행

소스를 가진 상태라면 서버를 따로 구성할 필요 없이 Loom이 띄워준다.

```
./gradlew runServer -Pmc=26.2
```

실행 디렉터리는 버전별로 갈라져 있다 (`run/26.2` 등). 콘솔에 `stop`을 입력하면 종료된다.

---

## 설정

`config/courierpost.json`에 생성된다. 첫 기동 시 기본값으로 만들어진다.

| 키 | 기본값 | 의미 |
| --- | --- | --- |
| `base_dimension_delay` | 8 | 모든 메시지에 붙는 기본 지연 (초) |
| `bird_speed` | 25.0 | 전서구 속도 (블록/초) |
| `nether_speed` | 16.0 | 네더에 있을 때의 속도 |
| `speed_variation` | 0.2 | 개체별 속도 편차. 0.2면 정해진 속도의 ±20% |
| `rain_multiplier` | 0.75 | 비 올 때 속도 배율 (오버월드만) |
| `thunder_multiplier` | 0.5 | 뇌우일 때 속도 배율 (오버월드만) |
| `bird_death_chance` | 0.002 | 비행 중 사망 확률. 사망하면 메시지는 영구 소실되고 발신자에게 알림이 간다 |
| `lost_chance` | 0.0 | 분실 확률. 아무 알림 없이 조용히 사라진다 |
| `use_coordinate_conversion` | false | 차원이 다를 때 좌표 처리 방식. 아래 설명 참조 |
| `deliver_offline_messages` | false | 수신자가 접속을 끊으면 전서구를 폐기할지 여부 |
| `save_birds` | true | 서버 재시작 시 비행 중인 전서구를 복원할지 여부 |
| `bird_max_lifetime` | 4800 | 이 시간(초)을 넘긴 전서구는 제거된다 |
| `show_bird` | true | 전서구를 실제 엔티티로 스폰할지 여부 |
| `global_chat_cooldown` | 10 | 일반 채팅 재발언 대기 시간 (초). 오퍼레이터는 면제 |

값 변경은 재시작 없이 즉시 반영된다.

```
/birdconfig set bird_speed 30
/birdconfig get bird_speed
/birdconfig reload
```

### use_coordinate_conversion

발신자와 수신자가 다른 차원에 있을 때의 동작이 갈린다.

- `false` — 전서구가 목적지 차원의 `0, 0`에 나타나 거기서부터 수신자에게 날아간다.
- `true` — 바닐라 차원 배율로 좌표를 환산한다. 네더 `100, 0`은 오버월드 `800, 0`이 된다.

---

## 명령어

전부 권한 레벨 4가 필요하다.

| 명령 | 설명 |
| --- | --- |
| `/birdconfig` | 설정 화면 열기. 1.21.6 이상은 바닐라 대화 상자, 그 아래 버전은 클릭 가능한 채팅 메뉴 |
| `/birdconfig get <키>` | 값 조회 |
| `/birdconfig set <키> <값>` | 값 변경, 즉시 반영 |
| `/birdconfig reload` | 설정 파일 다시 읽기 |
| `/birds` | 비행 중인 전서구 전체 목록 (발신자, 수신자, 차원, 속도, 경과 시간, 남은 거리) |
| `/birdtrack` | 자신이 보낸 전서구만 표시 |

---

## 성능 (대규모 서버 운영자용)

플레이어 100명 / 전서구 1000마리 조건에서 측정한 결과다.

| 조건 | TPS |
| --- | --- |
| 플레이어 100명, 전서구 0마리 | 19.56 |
| 플레이어 100명, 전서구 1000마리, `show_bird: true` | 4.45 |
| 플레이어 100명, 전서구 1000마리, `show_bird: false` | 20.01 |

**모드의 시뮬레이션 자체는 비용이 사실상 없다.** 1000마리를 매 틱 추적하면서도 20.01 TPS가 나온다. TPS를 떨어뜨리는 것은 스폰된 닭 1000마리를 주변 플레이어 전원에게 브로드캐스트하는 바닐라 엔티티 트래킹 비용이다.

따라서 규모가 커져 TPS가 문제되면 전서구 표시를 끈다.

```
/birdconfig set show_bird false
```

배달 로직은 그대로 동작하고 엔티티만 사라진다. 비행 중인 전서구가 있는 상태에서 꺼도 즉시 반영된다.

위 측정은 최악의 조건이었다. 봇 100명이 전부 스폰 지점에 겹쳐 있어 1000마리가 100명 전원의 시야에 동시에 들어갔다. 실제 서버는 플레이어가 흩어져 있으므로 이보다 낫다. 소규모 서버에서는 `show_bird`를 켜 두어도 무방하다.

---

## 지원 언어

한국어, 영어, 일본어. 플레이어의 Minecraft 언어 설정을 따라간다. 같은 서버에서 각자 다른 언어로 표시된다.

---

## 지원 버전

| jar | Fabric 지원 범위 | Forge 지원 범위 | Java | 설정 화면 | 닭 변종 |
| --- | --- | --- | --- | --- | --- |
| `*-1.0.1+26.4.1.jar` | 26.4.1 | | 25 | 상자 창 | 온대 / 온난 / 한랭 |
| `*-1.0.1+26.3.jar` | 26.3 | 26.3 | 25 | 대화 상자 | 온대 / 온난 / 한랭 |
| `*-1.0.1+26.2.jar` | 26.2 | 26.2 | 25 | 대화 상자 | 온대 / 온난 / 한랭 |
| `*-1.0.1+26.1.2.jar` | 26.1 ~ 26.1.2 | 26.1.2 | 25 | 대화 상자 | 온대 / 온난 / 한랭 |
| `*-1.0.1+1.21.11.jar` | 1.21.11 | 1.21.11 | 21 | 대화 상자 | 온대 / 온난 / 한랭 |
| `*-1.0.1+1.21.1.jar` | 1.21 ~ 1.21.1 | 1.21.1 | 21 | 채팅 메뉴 | 기본 닭 |
| `*-1.0.1+1.20.1.jar` | 1.20 ~ 1.20.1 | 1.20.1 | 17 | 채팅 메뉴 | 기본 닭 |

`*`는 `courierpost-fabric` 또는 `courierpost-forge`다. 표에 적힌 범위는 모두 실제 서버에 접속해 배달, 피드백, 발전과제까지 확인한 버전이다. 범위 밖 버전은 메타데이터에서 막혀 있어 로더가 거부한다.

1.20.2 ~ 1.20.6, 1.21.2 ~ 1.21.10은 지원하지 않는다. 이 구간은 발전과제, 텍스트 이벤트, 엔티티 생성 API가 달라 별도 호환 레이어가 필요하다.

버전 간 차이는 위 두 열뿐이고 배달 규칙, 명령어, 설정 키, 발전과제는 모든 버전에서 같다. 대화 상자 API는 1.21.6에, 닭 변종은 1.21.5에 추가됐으므로 그 이전 버전은 각각 채팅 메뉴와 기본 닭으로 대신한다.

## 빌드

버전 표는 `targets.gradle` 한 곳에 있고 세 빌드가 같이 읽는다. `-Pmc`로 대상 버전을 고르고, 산출물은 `dist/`에 모인다.

Fabric (루트, Gradle 9.5):

```
./gradlew collect -Pmc=26.3
```

Forge 1.21.1 이상 (`forge/`, ForgeGradle 7, Gradle 9.7):

```
cd forge
./gradlew collect -Pmc=26.3
```

Forge 1.20.1 (`forge-legacy/`, ForgeGradle 6, Gradle 8.8, JDK 21로 실행):

```
cd forge-legacy
./gradlew collect
```

대상 버전에 맞는 JDK(25, 21, 17)가 설치돼 있어야 한다. Forge 빌드는 첫 실행 때 Minecraft를 디컴파일하므로 메모리가 부족하면 `JAVA_TOOL_OPTIONS=-Xmx4G`로 상한을 건다.

개발 관련 상세 내용은 `HANDOFF.md`를 볼 것.

---

## 라이선스

MIT
