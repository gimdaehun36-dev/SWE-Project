# 작업 명세서 - 턴제 로그라이크 RPG

- 팀원: 김대훈(전투 담당), 양원근(게임 진행, GUI 담당)
- 저장소: https://github.com/(아이디)/(저장소 이름)
- 언어: Java (화면은 Swing 사용)

## 1. 프로그램 설명

전사, 마법사, 힐러, 도적 4명으로 파티를 만들어서 지하 1층부터 10층까지 내려가는 게임입니다. 층마다 정해진 몬스터랑 싸우고 10층 보스(드래곤)를 잡으면 클리어입니다.

전투에서 생긴 결과가 다음 층까지 그대로 이어지게 만들 생각입니다. 예를 들어 4층에서 독에 걸리면 5층에서도 독이 남아있고, 싸우다 죽은 캐릭터는 다시 살릴 수 없습니다.

역할은 이렇게 나눴습니다.
- 김대훈: 캐릭터, 스킬, 몬스터, 데미지 계산, 턴 순서 등 전투 관련 전부 (rpg.character, rpg.battle 패키지)
- 양원근: 층 이동, 보상, 휴식, 그리고 화면 전부 (rpg.run, rpg.ui 패키지)

제안서에서는 전투 코드가 화면 쪽 BattleView를 불러서 입력을 기다리는 식으로 하려고 했는데, 찾아보니 Swing에서 그렇게 하면 화면이 멈춘다고 해서 방식을 바꿨습니다. (5번 항목에 자세히 씀)

## 2. 기능

### 김대훈 (전투)
필수
- 캐릭터마다 HP, MP, 공격력, 방어력, 속도가 있음. HP는 0보다 작아지거나 최대치를 넘으면 안 됨
- 직업 4개, 직업마다 스킬 2개씩 (스킬 쓰면 MP 소모)
- 아군 최대 4명 vs 적 1~3명 전투
- 속도 빠른 순서대로 행동
- 아군은 플레이어가 행동 선택(공격/스킬/방어), 적은 정해둔 확률대로 랜덤 행동
- 상태이상: 독(매 턴 데미지), 기절(한 턴 쉼)
- 전투 끝나면 경험치 받고 레벨업

선택 (시간 남으면)
- 버프/디버프 스킬, 아이템 사용, 난이도

### 양원근 (진행, 화면)
필수
- 새 게임 시작하면 1층부터 시작
- 층마다 나오는 적은 미리 정해둠
- 층 넘어가도 HP, MP, 독, 죽은 거 유지
- 전투 이기면 보상 3개 중 1개 고르기, 3/6/9층 다음엔 휴식
- 10층 클리어하거나 전멸하면 결과 화면
- 전투 화면: HP바, MP, 상태이상, 행동 메뉴, 전투 로그

선택 (시간 남으면)
- 상점, 인벤토리, 이벤트 방, 저장/불러오기, 공격 효과

## 3. 게임 수치

일단 이렇게 정하고 해보면서 바꿀 예정입니다.

### 직업
| 직업 | HP | MP | 공격 | 방어 | 속도 | 스킬1 | 스킬2 |
|---|---|---|---|---|---|---|---|
| 전사 | 120 | 20 | 18 | 10 | 8 | 강타 (MP6, 공격력x1.6) | 휩쓸기 (MP10, 적 전체 x0.8) |
| 마법사 | 70 | 60 | 10 | 4 | 10 | 파이어볼 (MP8, x2.2) | 블리자드 (MP16, 적 전체 x1.4) |
| 힐러 | 80 | 50 | 8 | 6 | 9 | 힐 (MP8, 25+레벨x3 회복) | 정화 (MP6, 독/기절 해제) |
| 도적 | 85 | 30 | 14 | 6 | 15 | 독칼 (MP6, x1.0 + 독) | 급소 찌르기 (MP10, x1.3, 30% 기절) |

레벨업 하면 직업마다 스탯이 다르게 오름 (전사는 HP랑 방어, 마법사는 MP랑 공격 위주)

### 전투 규칙
- 데미지 = 공격력 x 배율 - 상대 방어력/2 (여기에 0.9~1.1 랜덤 곱함, 최소 1)
- 방어 누르면 다음 차례까지 방어력 2배
- 자기 차례 올 때마다 MP 2 회복
- 독: 차례마다 최대 HP의 8% 데미지, 3턴 동안. 전투 끝나도 안 풀림
- 기절: 한 번 쉼. 전투 끝나면 풀림
- 경험치: 잡은 적 경험치를 살아있는 사람끼리 나눠 가짐. 레벨업에 필요한 경험치는 20 x 현재레벨

### 몬스터
| 이름 | HP | 공격 | 방어 | 속도 | 행동 |
|---|---|---|---|---|---|
| 슬라임 | 40 | 8 | 2 | 5 | 그냥 공격만 함 |
| 고블린 | 55 | 12 | 4 | 12 | HP 제일 낮은 애 공격 70%, 독 찌르기 30% |
| 해골 병사 | 70 | 14 | 8 | 7 | 공격 80%, 방어 20% |
| 다크 메이지 | 50 | 16 | 3 | 11 | 마법 50%, 전체 마법 30%, 공격 20% |
| 드래곤(보스) | 600 | 24 | 12 | 9 | 물기 50%, 브레스(전체) 30%, 포효(기절) 20%. 피 30% 이하면 브레스 50%로 |

### 층
1층 슬라임2 / 2층 슬라임, 고블린 / 3층 고블린2 / 4층 해골, 슬라임2 / 5층 해골, 고블린2 / 6층 다크메이지, 해골 / 7층 다크메이지, 고블린2 / 8층 해골2, 다크메이지 / 9층 다크메이지2, 해골 / 10층 드래곤

- 3, 6, 9층 끝나면 휴식: HP 40%, MP 50% 회복 (죽은 사람은 안 살아나고 독도 안 풀림)
- 보상 종류: HP 회복, MP 회복, 공격력+2, 방어력+2, 최대HP+10, 독 해제 중에 랜덤 3개

## 4. UML

### 유스케이스 다이어그램

```mermaid
flowchart LR
    Player(["플레이어"])

    subgraph System["게임"]
        UC1(["새 게임 시작"])
        UC2(["층 들어가기"])
        UC3(["전투"])
        UC4(["행동 고르기"])
        UC5(["보상 고르기"])
        UC6(["휴식"])
        UC7(["결과 보기"])
    end

    Player --- UC1
    Player --- UC2
    Player --- UC4
    Player --- UC5
    Player --- UC7

    UC2 -. include .-> UC3
    UC3 -. include .-> UC4
    UC5 -. extend .-> UC3
    UC6 -. extend .-> UC5
    UC7 -. extend .-> UC3
```

### 클래스 다이어그램

```mermaid
classDiagram
    class GameCharacter {
        <<abstract>>
        -int hp
        -int mp
        -int attack
        -int defense
        -int speed
        +takeDamage(int amount) int
        +heal(int amount) int
        +useMp(int cost) boolean
        +isDead() boolean
        +compareTo(GameCharacter other) int
    }
    class PlayerCharacter {
        <<abstract>>
        -int level
        -int exp
        -List~Skill~ skills
        +gainExp(int amount)
        #onLevelUp()*
    }
    class Warrior
    class Mage
    class Healer
    class Rogue
    class Enemy {
        -EnemyType type
        -EnemyBehavior behavior
    }
    class Skill {
        <<interface>>
        +getMpCost() int
        +apply(user, targets, rng) List~BattleEvent~
    }
    class EnemyBehavior {
        <<interface>>
        +decide(self, players, rng) Action
    }
    class BattleEngine {
        +start() List~BattleEvent~
        +submit(Action action) List~BattleEvent~
        +isOver() boolean
        +getResult() BattleResult
    }
    class Run {
        -List~PlayerCharacter~ party
        -int floor
        +startFloor() BattleEngine
        +finishBattle(BattleResult result)
        +rest()
    }
    class GameFrame
    class BattlePanel

    GameCharacter <|-- PlayerCharacter
    GameCharacter <|-- Enemy
    PlayerCharacter <|-- Warrior
    PlayerCharacter <|-- Mage
    PlayerCharacter <|-- Healer
    PlayerCharacter <|-- Rogue
    PlayerCharacter o-- Skill
    Enemy --> EnemyBehavior
    BattleEngine o-- GameCharacter
    Run o-- PlayerCharacter
    Run ..> BattleEngine
    GameFrame o-- Run
    GameFrame *-- BattlePanel
    BattlePanel --> BattleEngine
```

## 5. 둘이 정한 인터페이스

양원근 쪽(화면)이 김대훈 쪽(전투)을 쓰는 방식입니다.

1. 층에 들어가면 Run이 살아있는 파티랑 몬스터 목록으로 BattleEngine을 만듦
2. 아군 차례면 화면에서 행동을 고르고 submit()으로 넘김
3. BattleEngine은 그 행동이랑 그 뒤 몬스터 행동까지 다 처리하고, 무슨 일이 있었는지 BattleEvent 리스트로 돌려줌
4. 화면은 그 리스트를 순서대로 전투 로그에 찍고 HP바를 바꿈
5. 전투 끝나면 getResult()로 결과 받음

```java
public class BattleEngine {
    public BattleEngine(List<PlayerCharacter> party, List<Enemy> enemies, Random rng)
    public List<BattleEvent> start()
    public PlayerCharacter getCurrentActor()   // 지금 행동할 아군
    public List<Skill> getUsableSkills()       // MP 되는 스킬만
    public List<Enemy> getAliveEnemies()       // 살아있는 적 (대상 고를 때)
    public List<BattleEvent> submit(Action action)
    public boolean isOver()
    public BattleResult getResult()
}

public class Action {
    // 공격, 스킬, 방어 중 하나 + 누가 + 무슨 스킬 + 누구한테
    // 스킬이 아니면 skill은 null, 방어나 적 전체 스킬이면 target은 null
    public Action(ActionType type, GameCharacter actor, Skill skill, GameCharacter target)
}

public class BattleEvent {
    public EventType getType()     // DAMAGE, HEAL, DEATH, STATUS 등
    public String getTargetName()
    public int getAmount()
    public String getMessage()     // 로그에 찍을 문장
}

public class BattleResult {
    public boolean isVictory()
    public List<PlayerCharacter> getSurvivors()
    public int getExp()
}
```

- MP 부족하거나 죽은 애를 대상으로 하면 submit()에서 예외 던짐. 화면에서는 애초에 못 누르게 막기로 함
- 랜덤은 전부 Random 객체 하나로 받아서 씀. seed 고정하면 같은 결과 나와서 버그 찾기 편함

## 6. 이렇게 만든 이유

**HP를 setter 말고 takeDamage(), heal()로 바꾼 이유**
원래 GameCharacter는 setHealthPoint()가 public이라서 HP가 마이너스가 되거나 최대치를 넘어도 막을 방법이 없었습니다. 메소드 두 개로만 바꿀 수 있게 하면 검사하는 코드를 한 곳에만 넣으면 됩니다.

**직업은 상속, 몬스터는 enum으로 한 이유**
직업은 레벨업할 때 오르는 스탯이 다 달라서 PlayerCharacter를 상속받고 onLevelUp()을 각자 만들게 했습니다. 몬스터는 수치만 다르고 하는 건 똑같아서 클래스 5개 만드는 대신 Enemy 하나에 EnemyType enum으로 구분했습니다.

**스킬을 인터페이스로 만든 이유**
수업 과제 때는 Mage에 castSpell(), Healer에 회복 메소드가 따로 있어서 전투 코드에서 직업마다 if문을 써야 했습니다. 스킬을 Skill 인터페이스로 만들면 전투 코드는 skill.apply()만 부르면 되고, 스킬을 추가해도 전투 코드를 안 고쳐도 됩니다. 몬스터 행동(EnemyBehavior)도 같은 이유로 인터페이스로 뺐습니다. 수업 때 한 DieselEngineMountable 예제랑 비슷한 방식입니다.

**전투 코드가 화면을 안 부르게 한 이유**
Swing은 버튼을 눌러야 코드가 실행되는 방식이라서, 전투 코드가 입력을 기다리면서 멈춰 있으면 화면도 같이 멈춥니다. 그래서 화면에서 행동을 넘겨주면 전투 코드가 계산만 하고 결과를 BattleEvent로 돌려주게 했습니다. 이렇게 하면 김대훈은 화면 없이 콘솔로 전투를 테스트할 수 있고, 양원근은 전투가 다 안 만들어져도 화면을 먼저 만들 수 있어서 따로 작업하기 편합니다.

**층 넘어가도 상태가 유지되는 방법**
전투 끝나도 캐릭터 객체를 버리지 않고 Run이 계속 가지고 있습니다. 다음 층에서 같은 객체로 전투를 다시 시작하니까 HP랑 독이 그대로 남아있습니다. 죽은 캐릭터는 Run에서 다음 전투에 안 넣으면 됩니다.

**턴 순서**
수업 때 ComparableExample에서 HP로 정렬했던 것처럼, compareTo()를 속도 기준으로 바꿔서 Collections.sort()로 정렬합니다.
