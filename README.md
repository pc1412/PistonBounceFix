# PistonBounceFixPaper 0.1.1 — Paper 26.4.1 alpha1

Minecraft **26.4.1 / Paper API 26.4.1.build.79-alpha / Java 25** 대응 빌드입니다. 기존 Paper 26.3용 실험판은 별도 릴리스로 유지합니다.

## 목적

xjuunn의 [piston-bounce-fix](https://github.com/xjuunn/piston-bounce-fix)는 멀티플레이에서 피스톤이 슬라임 블록 위의 플레이어를 제대로 튕기지 못하는 문제를 서버의 내부 메서드에 Mixin을 적용해 수정합니다. 이 프로젝트는 해당 버그에 대한 **독립적인 Paper API 기반 우회 실험**입니다. Fabric 모드의 기계적인 변환이나 동일한 내부 패치가 아닙니다.

## 설치

1. 대상 Paper 26.4.1 서버를 중지합니다.
2. JAR를 서버의 `plugins/` 폴더에 복사합니다.
3. 서버를 시작합니다. Fabric이나 클라이언트 모드는 필요 없습니다.
4. 설정은 `plugins/PistonBounceFixPaper/config.yml`에서 변경하고 서버를 재시작합니다.
5. 제거하려면 서버를 중지한 후 JAR를 삭제합니다.

## 처리 방식

- 위 방향으로 확장되는 피스톤의 이동 블록 목록 중 슬라임 블록을 검사합니다.
- 실제로 슬라임 상단과 겹치고 발이 상단에 접촉한 플레이어만 예약합니다.
- 기본 3틱 후 슬라임이 목적지에 존재하고 여전히 표면에 접촉한 플레이어인지 검증합니다.
- 현재 Y 속도와 설정된 최소 상승 속도(기본 1.0 blocks/tick) 중 큰 값을 절대 속도로 적용합니다. 수평 속도는 유지합니다. 이미 상승한 플레이어, 공중 비행/활공 중인 플레이어, 관전자, 수영 중인 플레이어, 탑승 플레이어는 제외합니다.
- 예약 중에는 플레이어별 후보를 모아 단 한 번의 보정만 수행합니다.
- 피스톤 이벤트의 취소를 존중하며, 서버 이동 검증 또는 안티치트의 예외를 설정하지 않습니다.
- NMS, Mixin, 런타임 패치 및 외부 라이브러리 의존성 없음.

## 설정

| 항목 | 기본값 | 설명 |
| --- | --- | --- |
| enabled | true | 기능 활성화 |
| delay-ticks | 3 | 보정 지연(1~5 서버 틱) |
| launch-velocity | 1.0 | 최소 상승 속도(0.1~1.0 blocks/tick) |
| contact-tolerance | 0.20 | 상단 접촉 허용 범위(0.05~0.25 블록) |
| debug | false | 후보, 보정, 제외 로그 |

## 실제 서버 테스트 절차

테스트 월드에서 생존 모드로 다음을 실행합니다.

1. 상향 피스톤 바로 위에 슬라임 블록을 배치하고 피스톤을 작동시키는 버튼이나 레드스톤 회로를 만듭니다.
2. 플러그인 **미설치** 상태에서 슬라임 위에 플레이어를 올리고 10회 이상 비교 실험합니다.
3. 플러그인을 설치하고 `debug: true` 설정 후 재시작합니다. 같은 회로에서 동일하게 재현합니다.
4. 서버 로그의 `Candidate`, `Corrected`, `Skipped` 여부를 확인합니다.
5. 일반 블록, 옆에 서 있는 플레이어, 정상적으로 도약하는 플레이어, 여러 슬라임 블록, 일반/끈끈이 피스톤, 낮은/높은 지연 연결에서도 비교합니다.
6. 정상적으로 떠오른 플레이어에 추가 보정이 발생하거나 움직임 검증/안티치트 경고가 증가하는지 확인합니다.

## 한계

- 원본은 피스톤의 내부 속도 처리와 충돌 검증 로직 자체를 변경하는 반면, 이 플러그인은 관찰 후 플레이어 속도를 한 번 보정합니다.
- 위 방향 확장만 대상으로 하며 수평 및 하향 피스톤, 수축, 다른 임펄스는 수정하지 않습니다.
- 서버 위치와 클라이언트 위치의 불일치, 네트워크 지연 및 이동 검증 때문에 보정이 실패하거나 정상 도약에 추가 보정이 나타날 수 있습니다. 지연 및 접촉 허용 범위 조정이 필요할 수 있습니다.
- Paper 26.3 실서버에서 운영자가 연속 도약 및 이동 검증 경고 없음, 최종 테스트 성공을 보고했습니다. Paper 26.4.1 빌드의 별도 실서버 검증은 아직 필요합니다.
- Folia, Spigot 및 명시하지 않은 Minecraft 버전은 검증/지원 대상이 아닙니다.

## 빌드

Java 25, Maven 3.9 이상:

```bash
mvn clean verify
```

결과 JAR: `target/PistonBounceFixPaper-0.1.1-Paper26.4.1-alpha1.jar`

원본 프로젝트는 CC0 1.0 Universal입니다. `NOTICE.md`, `THIRD_PARTY_LICENSE.txt`를 참조하세요. 새 Paper 플러그인은 MIT License(`LICENSE`)로 배포합니다.

## 사전 빌드 다운로드

- [Paper 26.4.1 JAR](dist/PistonBounceFixPaper-0.1.1-Paper26.4.1-alpha1.jar)
- [Paper 26.3 JAR (실서버 테스트 성공)](dist/PistonBounceFixPaper-0.1.0-Paper26.3-experimental.jar)
- [SHA-256 체크섬](dist/SHA256SUMS)
- [GitHub Releases](https://github.com/pc1412/PistonBounceFix/releases)

빌드 검증: Java 25 / Paper API 26.4.1.build.79-alpha, Maven `clean verify`, 기하 및 속도 단위 테스트 7개 통과.
