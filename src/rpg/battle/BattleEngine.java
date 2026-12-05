package rpg.battle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import rpg.character.Enemy;
import rpg.character.PlayerCharacter;
import rpg.character.GameCharacter;
import rpg.character.Skill;
import rpg.character.StatusEffect;
import rpg.character.StatusType;
import rpg.character.TargetType;

// 전투 한 번을 처음부터 끝까지 진행하는 클래스. (김대훈 담당)
//
// [화면(양원근)이 이 클래스를 쓰는 순서]
//  1. Run.startFloor()가 new BattleEngine(살아있는 아군, 이번 층 몬스터, rng)로 만든다.
//  2. 화면이 start()를 부르고, 돌려받은 이벤트들을 로그에 찍는다.
//  3. isOver()가 false면 getCurrentActor()로 누구 차례인지 보고 행동 메뉴를 띄운다.
//  4. 플레이어가 고르면 Action을 만들어서 submit(action)을 부르고, 돌려받은 이벤트를 찍는다.
//  5. isOver()가 true가 될 때까지 3~4 반복.
//  6. 끝나면 getResult()로 결과를 받아서 Run.finishBattle()에 넘긴다.
//
// [중요한 규칙]
//  - 이 클래스는 Swing(javax.swing)을 import 하면 안 된다. 화면을 직접 부르지 않는다.
//  - 입력을 "기다리면서 멈추는" 코드를 쓰면 안 된다 (Scanner 같은 것).
//    submit()은 받은 행동을 처리하고, 다음 아군 차례가 올 때까지 몬스터 행동을 다 처리한 다음 바로 return 한다.
//  - 랜덤은 전부 생성자로 받은 rng만 쓴다. 같은 seed를 넣으면 같은 전투가 나와서 버그 찾기 쉽다.
//
// [턴 순서] (명세서 3번 전투 규칙)
//  - 라운드 시작할 때 살아있는 캐릭터 전부를 리스트에 넣고 Collections.sort() 하면
//    GameCharacter.compareTo() 덕분에 속도 빠른 순서로 정렬된다.
//  - 그 순서대로 한 명씩 행동. 다 끝나면 다음 라운드.
//  - 라운드 중간에 죽은 캐릭터는 차례가 와도 건너뛴다.
//
// [구현 힌트] 필드를 더 추가해도 된다. 예를 들면
//  - List<GameCharacter> turnOrder : 이번 라운드 행동 순서
//  - int turnIndex                 : 지금 몇 번째 사람 차례인지
//  - PlayerCharacter currentActor  : 지금 행동을 기다리는 아군
//  - int totalExp                  : 잡은 몬스터 경험치 합
public class BattleEngine {
    private static final int TURN_MP_RECOVERY = 2;
    private static final double POISON_DAMAGE_RATIO = 0.08;
    private List<PlayerCharacter> party; // 이번 전투에 나온 아군 (처음부터 살아있는 사람만 들어옴)
    private List<Enemy> enemies;         // 이번 층 몬스터
    private Random rng;                  // 모든 랜덤 계산에 쓸 객체
    private List<GameCharacter> turnOrder;
    private int turnIndex;
    private PlayerCharacter currentActor;
    private boolean started;
    private boolean finished;
    private BattleResult result;
    // party: 살아있는 아군만 넘긴다 (죽은 사람은 Run이 미리 빼고 넘김). 1~4명
    // enemies: 이번 층 몬스터. 1~3마리
    // rng: 랜덤 객체. 테스트할 땐 new Random(42)처럼 숫자를 넣으면 매번 같은 결과가 나옴
    public BattleEngine(List<PlayerCharacter> party, List<Enemy> enemies, Random rng) {
        // 리스트를 복사해서 저장 (밖에서 원래 리스트를 고쳐도 전투에 영향 없게)
        this.party = new ArrayList<>(party);
        this.enemies = new ArrayList<>(enemies);
        this.rng = rng;
        this.turnOrder = new ArrayList<>();
        this.turnIndex = 0;
        this.currentActor = null;
        this.started = false;
        this.finished = false;
        this.result = null;
    }

    // 전투를 시작한다. 한 번만 부른다.
    //
    // 첫 라운드 순서를 정하고, 첫 아군 차례가 오거나 전투가 끝날 때까지 진행한다.
    // (속도 빠른 몬스터가 먼저면 그 몬스터 행동까지 여기서 처리됨)
    //
    // 리턴: 그동안 일어난 일 (화면이 로그에 찍음)
    public List<BattleEvent> start() {
        // TODO(김대훈)
        // 1. 이벤트 담을 리스트 만들기
        // 2. 라운드 순서 정하기 (살아있는 캐릭터 정렬)
        // 3. 아군 차례가 나올 때까지 몬스터 행동 처리 (submit의 3번과 같은 과정이라 메소드로 빼면 편함)
        // 4. 이벤트 리스트 리턴
        if (started) {
            throw new IllegalStateException("전투는 1회만 시작 가능함");
        }
        started = true;
        List<BattleEvent> events = new ArrayList<>();
        if (isOver()) {
            finalizeBattle(events);
            return events;
        }
        buildTurnOrder();
        advanceUntilNextPlayerOrEnd(events);
        return events;
    }
    
    // 지금 행동을 골라야 하는 아군.
    // 화면은 이걸 보고 "전사의 차례" 표시와 행동 메뉴를 띄운다.
    public PlayerCharacter getCurrentActor() {
        // TODO(김대훈)
        return currentActor;
    }

    // 지금 차례인 아군이 쓸 수 있는 스킬만 돌려준다 (MP가 충분한 것만).
    // 화면은 여기 없는 스킬 버튼을 비활성화한다.
    public List<Skill> getUsableSkills() {
        // TODO(김대훈)
        // getCurrentActor().getSkills() 중에서 skill.getMpCost() <= 현재 MP 인 것만 담아서 리턴
        List<Skill> usable = new ArrayList<>();
        if (currentActor == null) {
            return usable;
        }
        for (Skill skill : currentActor.getSkills()) {
            if (skill.getMpCost() <= currentActor.getMp()) {
                usable.add(skill);
            }
        }
        return usable;
    }

    // 살아있는 적 리스트.
    // 화면에서 공격 대상 고르는 버튼을 만들 때, 전체 공격 스킬 대상 리스트 만들 때 쓴다.
    public List<Enemy> getAliveEnemies() {
        // TODO(김대훈)
        // enemies 중에서 isDead()가 false인 것만 담아서 리턴
        List<Enemy> alive = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (!enemy.isDead()) {
                alive.add(enemy);
            }
        }
        return alive;
    }

    // 플레이어가 고른 행동을 실행한다.
    //
    // 아군 행동 하나만 처리하는 게 아니라, 그 뒤에 이어지는 몬스터 행동까지
    // "다음 아군 차례가 오거나 전투가 끝날 때까지" 전부 처리하고 return 한다.
    //
    // 잘못된 행동이면 예외를 던지고 아무것도 바꾸지 않는다.
    //  - 지금 차례가 아닌 캐릭터의 행동     -> IllegalArgumentException
    //  - MP가 부족한 스킬                  -> IllegalArgumentException
    //  - 이미 죽은 대상                    -> IllegalArgumentException
    //  - 전투가 이미 끝났는데 부름          -> IllegalStateException
    //
    // action: 화면이 만든 행동
    // 리턴: 그동안 일어난 일 전부 (순서대로)
    public List<BattleEvent> submit(Action action) {
        // TODO(김대훈)
        // 1. 위의 잘못된 경우인지 검사 (검사 먼저 다 하고, 그 다음에 상태를 바꿀 것)
        // 2. 행동 실행
        //    - ATTACK: DamageCalculator 같은 걸로 데미지 계산 -> target.takeDamage()
        //    - SKILL : actor.useMp() 하고, 대상 리스트를 만들어서 skill.apply(actor, 대상리스트, rng)
        //              대상 리스트: action.getTarget()이 null이면(전체 스킬) 살아있는 적 전부, 아니면 그 1명만
        //    - DEFEND: actor.addStatus(new StatusEffect(StatusType.DEFEND, 1))
        //    - 맞은 캐릭터가 죽었으면 DEATH 이벤트 추가
        // 3. 다음 차례로 넘기기. 몬스터 차례면 behavior.decide()로 행동 정해서 실행, 아군 차례 나올 때까지 반복
        //    - 차례 시작할 때: MP +2, 독이면 데미지, 기절이면 건너뛰기, 방어 상태 풀기
        // 4. 한쪽이 전멸했으면 BATTLE_END 이벤트, 이겼으면 경험치 나눠주기 (gainExp)
        // 5. 이벤트 리스트 리턴
        validateAction(action);

        List<BattleEvent> events = new ArrayList<>();
        executeAction(action, events);
        currentActor = null;

        if (isOver()) {
            finalizeBattle(events);
        } else {
            advanceUntilNextPlayerOrEnd(events);
        }
        return events;
    }

    // 아군이 전멸했거나 적이 전멸했으면 true
    public boolean isOver() {
        // TODO(김대훈)
        return getAlivePlayers().isEmpty() || getAliveEnemies().isEmpty();
    }

    // 전투 결과. isOver()가 true일 때만 부를 것.
    //
    // 돌려주기 전에 해야 할 것:
    //  - 경험치 나눠주기, 레벨업 (이미 했으면 생략)
    //  - 기절, 방어 상태는 지우기. 독은 지우지 않는다! (다음 층까지 이어져야 함)
    public BattleResult getResult() {
        // TODO(김대훈)
        if (!isOver()) {
            throw new IllegalStateException("전투가 아직 끝나지 않았습니다.");
        }
        if (!finished) {
            finalizeBattle(new ArrayList<>());
        }
        return result;
    }
    private void buildTurnOrder() {
        turnOrder = new ArrayList<>();
        turnOrder.addAll(getAlivePlayers());
        turnOrder.addAll(getAliveEnemies());
        Collections.sort(turnOrder);
        turnIndex = 0;
    }
    private void advanceUntilNextPlayerOrEnd(List<BattleEvent> events) {
        currentActor = null;

        while (!isOver()) {
            if (turnIndex >= turnOrder.size()) {
                buildTurnOrder();
                if (turnOrder.isEmpty()) {
                    break;
                }
            }

            GameCharacter actor = turnOrder.get(turnIndex++);
            if (actor.isDead()) {
                continue;
            }

            boolean canAct = processTurnStart(actor, events);
            if (isOver()) {
                break;
            }
            if (!canAct) {
                continue;
            }

            if (actor.isPlayerSide()) {
                currentActor = (PlayerCharacter) actor;
                return;
            }

            Enemy enemy = (Enemy) actor;
            Action enemyAction = enemy.getBehavior()
                    .decide(enemy, getAlivePlayers(), getAliveEnemies(), rng);
            executeAction(enemyAction, events);
        }

        if (isOver()) {
            finalizeBattle(events);
        }
    }
    private boolean processTurnStart(GameCharacter actor, List<BattleEvent> events) {
        events.add(new BattleEvent(
                EventType.TURN_START,
                actor.getName(),
                0,
                actor.getName() + "의 차례"
        ));

        actor.removeStatus(StatusType.DEFEND);
        actor.restoreMp(TURN_MP_RECOVERY);

        if (actor.hasStatus(StatusType.POISON)) {
            int poisonDamage = Math.max(1, (int) (actor.getMaxHp() * POISON_DAMAGE_RATIO));
            int actualDamage = actor.takeDamage(poisonDamage);
            events.add(new BattleEvent(
                    EventType.STATUS,
                    actor.getName(),
                    actualDamage,
                    actor.getName() + "이(가) 독으로 " + actualDamage + " 데미지"
            ));

            boolean expired = tickPoison(actor);
            if (actor.isDead()) {
                events.add(new BattleEvent(
                        EventType.DEATH,
                        actor.getName(),
                        0,
                        actor.getName() + "이(가) 쓰러졌다"
                ));
                return false;
            }
            if (expired) {
                events.add(new BattleEvent(
                        EventType.STATUS,
                        actor.getName(),
                        0,
                        actor.getName() + "의 독이 풀렸다"
                ));
            }
        }

        if (actor.hasStatus(StatusType.STUN)) {
            actor.removeStatus(StatusType.STUN);
            events.add(new BattleEvent(
                    EventType.STATUS,
                    actor.getName(),
                    0,
                    actor.getName() + "은(는) 기절해서 이번 차례를 쉰다"
            ));
            return false;
        }

        return true;
    }
    private boolean tickPoison(GameCharacter actor) {
        for (StatusEffect effect : actor.getStatuses()) {
            if (effect.getType() == StatusType.POISON) {
                effect.decrease();
                if (effect.isOver()) {
                    actor.removeStatus(StatusType.POISON);
                    return true;
                }
                return false;
            }
        }
        return false;
    }
    private void validateAction(Action action) {
        if (isOver()) {
            throw new IllegalStateException("전투가 이미 끝났습니다.");
        }
        if (action == null || action.getType() == null) {
            throw new IllegalArgumentException("행동이 올바르지 않습니다.");
        }
        if (currentActor == null || action.getActor() != currentActor) {
            throw new IllegalArgumentException("지금 차례가 아닌 캐릭터의 행동입니다.");
        }

        switch (action.getType()) {
            case ATTACK:
                if (action.getTarget() == null || action.getTarget().isDead()) {
                    throw new IllegalArgumentException("유효하지 않거나 이미 죽은 대상입니다.");
                }
                break;
            case SKILL:
                Skill skill = action.getSkill();
                if (skill == null) {
                    throw new IllegalArgumentException("사용할 스킬이 없습니다.");
                }
                if (currentActor.getMp() < skill.getMpCost()) {
                    throw new IllegalArgumentException("MP가 부족합니다.");
                }
                if (skill.getTargetType() != TargetType.ALL_ENEMIES) {
                    if (action.getTarget() == null || action.getTarget().isDead()) {
                        throw new IllegalArgumentException("유효하지 않거나 이미 죽은 대상입니다.");
                    }
                }
                break;
            case DEFEND:
                break;
            default:
                throw new IllegalArgumentException("지원하지 않는 행동 타입입니다.");
        }
    }
    private void executeAction(Action action, List<BattleEvent> events) {
        GameCharacter actor = action.getActor();

        switch (action.getType()) {
            case ATTACK: {
                GameCharacter target = action.getTarget();
                events.add(new BattleEvent(
                        EventType.ATTACK,
                        target.getName(),
                        0,
                        actor.getName() + "의 공격!"
                ));

                int damage = DamageCalculator.calculate(actor, target, 1.0, rng);
                int actualDamage = target.takeDamage(damage);
                events.add(new BattleEvent(
                        EventType.DAMAGE,
                        target.getName(),
                        actualDamage,
                        target.getName() + "에게 " + actualDamage + " 데미지"
                ));

                if (target.isDead()) {
                    events.add(new BattleEvent(
                            EventType.DEATH,
                            target.getName(),
                            0,
                            target.getName() + "이(가) 쓰러졌다"
                    ));
                }
                break;
            }
            case SKILL: {
                Skill skill = action.getSkill();
                int mpCost = skill.getMpCost();
                if (mpCost > 0 && !actor.useMp(mpCost)) {
                    throw new IllegalArgumentException("MP가 부족합니다.");
                }

                events.add(new BattleEvent(
                        EventType.SKILL,
                        null,
                        mpCost,
                        actor.getName() + "의 " + skill.getName() + "!"
                ));

                List<GameCharacter> targets = resolveSkillTargets(actor, action.getTarget());
                List<GameCharacter> aliveBefore = new ArrayList<>();
                for (GameCharacter target : targets) {
                    if (!target.isDead()) {
                        aliveBefore.add(target);
                    }
                }

                List<BattleEvent> skillEvents = skill.apply(actor, targets, rng);
                if (skillEvents != null) {
                    events.addAll(skillEvents);
                }

                for (GameCharacter target : aliveBefore) {
                    if (target.isDead()) {
                        events.add(new BattleEvent(
                                EventType.DEATH,
                                target.getName(),
                                0,
                                target.getName() + "이(가) 쓰러졌다"
                        ));
                    }
                }
                break;
            }
            case DEFEND: {
                actor.addStatus(new StatusEffect(StatusType.DEFEND, 1));
                events.add(new BattleEvent(
                        EventType.STATUS,
                        actor.getName(),
                        0,
                        actor.getName() + "이(가) 방어 태세를 취했다"
                ));
                break;
            }
        }
    }
    private List<GameCharacter> resolveSkillTargets(GameCharacter actor, GameCharacter explicitTarget) {
        List<GameCharacter> targets = new ArrayList<>();
        if (explicitTarget != null) {
            targets.add(explicitTarget);
            return targets;
        }
        if (actor.isPlayerSide()) {
            targets.addAll(getAliveEnemies());
        } else {
            targets.addAll(getAlivePlayers());
        }
        return targets;
    }

    private void finalizeBattle(List<BattleEvent> events) {
        if (finished) {
            return;
        }
        finished = true;
        currentActor = null;

        boolean victory = !getAlivePlayers().isEmpty() && getAliveEnemies().isEmpty();

        for (PlayerCharacter member : party) {
            member.removeStatus(StatusType.STUN);
            member.removeStatus(StatusType.DEFEND);
        }

        List<PlayerCharacter> survivors = getAlivePlayers();
        int expPerSurvivor = 0;

        if (victory && !survivors.isEmpty()) {
            int totalExp = 0;
            for (Enemy enemy : enemies) {
                if (enemy.isDead()) {
                    totalExp += enemy.getExpReward();
                }
            }
            expPerSurvivor = totalExp / survivors.size();
            for (PlayerCharacter survivor : survivors) {
                survivor.gainExp(expPerSurvivor);
            }
        }

        result = new BattleResult(victory, survivors, expPerSurvivor);
        events.add(new BattleEvent(
                EventType.BATTLE_END,
                null,
                expPerSurvivor,
                victory ? "승리!" : "전멸..."
        ));
    }

    private List<PlayerCharacter> getAlivePlayers() {
        List<PlayerCharacter> alive = new ArrayList<>();
        for (PlayerCharacter member : party) {
            if (!member.isDead()) {
                alive.add(member);
            }
        }
        return alive;
    }
                
}
