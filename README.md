# SWE-Project: 턴제 로그라이크 RPG

소프트웨어 공학 기말 팀 프로젝트

- 김대훈: 전투 (rpg.character, rpg.battle)
- 양원근: 게임 진행, 화면 (rpg.run, rpg.ui)

## 실행 방법

Java 17 이상 필요

Windows (명령 프롬프트, 프로젝트 폴더에서)
```
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out rpg.Main
```

Mac, Linux
```
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out rpg.Main
```

IntelliJ나 이클립스에서는 `src` 폴더를 소스 폴더로 잡고 `rpg.Main`을 실행하면 됩니다.

## 폴더 구조

```
src/rpg/
  Main.java        시작
  character/       캐릭터, 직업, 몬스터, 스킬 (김대훈)
  battle/          전투 진행 (김대훈)
  run/             층, 보상, 휴식 (양원근)
  ui/              화면 (양원근)
docs/
  srs.md           작업 명세서
```

코드에 `TODO(이름)` 붙은 곳이 각자 만들 부분입니다.

## 사용 설명서

(완성되면 작성)
