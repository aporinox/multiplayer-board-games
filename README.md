# Multiplayer Board Games

TCP 소켓으로 여러 명이 함께 플레이하는 보드게임 두 편입니다.
서울대학교 컴퓨터프로그래밍(2024년 2학기) 과제로 시작했습니다.

| 폴더 | 게임 | 인원 | 서버 | 클라이언트 |
|---|---|---|---|---|
| [`davinci-code-cpp`](davinci-code-cpp) | 다빈치 코드 | 2인 | C++ · Boost.Asio | C++ · raylib (Windows) |
| [`onecard-java`](onecard-java) | 원카드 | 2~4인 | Java (외부 프레임워크 없음) | Android (Java) |

두 게임은 서버와 클라이언트의 역할 분담이 다릅니다.

- **다빈치 코드**: 서버가 덱, 손패, 턴, 추리 판정 등 대부분의 게임 로직을 처리합니다. 클라이언트는 서버가 보낸 상태를 화면에 그리고, 카드 선택·추리 같은 입력을 서버로 보냅니다.
- **원카드**: 카드를 낼 수 있는지 판정하는 규칙은 앱이 처리하고, 서버는 덱 셔플과 카드 배분, 턴 순서, 특수 카드(J·Q·K) 효과, 공격 누적, 생존·탈락 판정을 맡아 결과를 플레이어들에게 전달합니다.

결과 보고서는 [`docs`](docs)에 있습니다.

---

## 다빈치 코드 (C++)

흰색·검은색 카드 각 13장(숫자 0~11과 조커)으로, 상대가 숨긴 카드의 숫자를 추리하는 2인용 게임입니다.

### 구조

```
davinci-code-cpp/CppProject_VS2022
├─ Common   Card, Cards, Player, Packet   서버·클라이언트 공용 (패킷 직렬화 포함)
├─ Server   Server, GameManager, Board
└─ Client   Client, GameManager, GuiManager (raylib 화면)
```

### 빌드

- Visual Studio 2022 (v143), Windows
- 의존성은 [vcpkg](https://github.com/microsoft/vcpkg)로 설치합니다.

```powershell
vcpkg install boost-asio boost-thread raylib --triplet x64-windows
vcpkg integrate install
```

`CppProject_VS2022.sln`을 열고 플랫폼을 x64로 둔 채 `Server`, `Client`를 각각 빌드합니다.

### 실행

```powershell
Server.exe [port]          # 기본 포트 3333
Client.exe [ip] [port]     # 기본 127.0.0.1 3333
```

서버를 먼저 켭니다. 클라이언트 창에서 플레이어 이름을 입력하고 Join을 누르면 서버에 등록되며, 두 명이 등록되면 게임이 자동으로 시작됩니다.

- 카드 선택과 버튼은 마우스로, 추리할 값은 위/아래 화살표 키로 조절합니다.

---

## 원카드 (Java 서버 + Android 앱)

트럼프 카드로 하는 2~4인용 원카드입니다.

- 공격 카드: A, 2, 흑색 조커, 색깔 조커 (효과가 누적되며, 더 강한 공격 카드로 다음 플레이어에게 넘길 수 있음)
- 특수 카드: J 점프, Q 방향 전환, K 한 번 더
- 카드를 모두 내면 생존, 손에 든 카드가 20장 이상이 되면 탈락

### 구조

```
onecard-java
├─ OneCardServer                 IntelliJ 프로젝트 (순수 Java)
│  └─ src/com/aporinox/onecard
│     ├─ Server.java             접속 수락, 수신·처리·송신 스레드
│     ├─ game/                   게임 진행, 카드, 공격 카드
│     └─ network/
│        ├─ packet/              init · lobby · ingame 패킷
│        └─ serverhandler/       패킷 종류별 처리기
└─ OneCard                       Android Studio 프로젝트
   └─ ClientApplication/src/main/java/com/aporinox/onecard
      ├─ activity/               Main(접속) → Lobby → Game → Result
      └─ network/clienthandler/  서버 패킷 종류별 처리기
```

패킷은 서버와 앱에 같은 클래스로 정의되어 있고, 새 메시지는 패킷 클래스와 처리기를 하나씩 추가하는 것으로 늘릴 수 있습니다.

### 실행

**서버**
1. IntelliJ IDEA에서 `onecard-java/OneCardServer`를 엽니다. (JDK 22로 개발)
2. `com.aporinox.onecard.Server`를 실행합니다. 첫 번째 인자로 포트를 줄 수 있고, 기본값은 8888입니다.
   jar로 빌드했다면 `java -jar OneCardServer.jar [port]`로 실행합니다.

**앱**
1. Android Studio에서 `onecard-java/OneCard`를 엽니다. (minSdk 24, targetSdk 34)
2. 서버와 같은 네트워크의 기기나 에뮬레이터에서 실행합니다.
3. 서버 IP, 포트, 사용자 이름(영문·숫자·밑줄 3~8자)을 입력해 접속합니다.
4. 로비에서 모든 플레이어가 Ready를 누르면 Start 버튼이 나타나고, 누구든 Start를 누르면 인원(2~4명)을 확인한 뒤 게임이 시작됩니다.
5. 자기 차례에 카드를 가운데로 드래그해 내고, END TURN으로 차례를 마칩니다.

게임이 끝나 결과 화면이 나온 뒤 새 게임을 하려면 서버와 앱을 모두 다시 시작해야 합니다.

---

## 문서

- [`docs/davinci-code-report.pdf`](docs/davinci-code-report.pdf) 다빈치 코드 결과 보고서
- [`docs/onecard-report.pdf`](docs/onecard-report.pdf) 원카드 결과 보고서
