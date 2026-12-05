package rpg.character;

import java.util.ArrayList;
import java.util.List;

// 모든 캐릭터(아군, 몬스터)의 부모 클래스.
//
// 수업 때 받은 GameCharacter.java를 고친 버전이다. 바뀐 점:
//  1. MP, 방어력, 속도, 상태이상 추가
//  2. setHealthPoint()를 없애고 takeDamage(), heal()로만 HP를 바꾸게 함
//     -> 원래는 HP가 마이너스가 되거나 최대치를 넘어도 막을 방법이 없었음.
//        이제 검사하는 코드가 이 두 메소드 안에만 있으면 됨 (명세서 6번)
//  3. compareTo()를 이름 순서 대신 속도 순서로 바꿈 (턴 순서 정렬용)
//  4. abstract 클래스로 바꿈. 직접 new GameCharacter() 못 하고
//     PlayerCharacter(아군)나 Enemy(몬스터)로만 만들 수 있다.
//
// 상속 구조
//  GameCharacter 를 PlayerCharacter, Enemy 가 상속
//  PlayerCharacter 를 Warrior, Mage, Healer, Rogue 가 상속
public abstract class GameCharacter implements Comparable<GameCharacter> {
    private String name;    // 화면, 로그에 나오는 이름
    private int maxHp;      // 최대 HP
    private int hp;         // 현재 HP. 0이면 죽은 것
    private int maxMp;      // 최대 MP (몬스터는 0)
    private int mp;         // 현재 MP
    private int attack;     // 공격력
    private int defense;    // 방어력
    private int speed;      // 속도. 높을수록 먼저 행동
    private List<StatusEffect> statuses = new ArrayList<>(); // 지금 걸려 있는 상태이상들

    // 처음 만들 때는 HP, MP가 꽉 찬 상태.
    public GameCharacter(String name, int maxHp, int maxMp, int attack, int defense, int speed) {
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.maxMp = maxMp;
        this.mp = maxMp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
    }

    // 아군이면 true, 몬스터면 false.
    // 자식 클래스가 꼭 구현해야 함 (PlayerCharacter, Enemy에서 이미 구현해 둠).
    // 턴 순서에서 속도가 같을 때 아군을 먼저 하게 하거나, 행동이 누구 편인지 구분할 때 씀.
    public abstract boolean isPlayerSide();

    // 데미지를 받는다.
    //
    // 예) HP 50인데 80 데미지 -> HP 0, 리턴값 50 (실제로 깎인 건 50이니까)
    //
    // amount: 받는 데미지 (방어력 계산은 이미 끝난 최종 값)
    // 리턴: 실제로 깎인 HP 양
    public int takeDamage(int amount) {
        // TODO(김대훈)
        // 1. 실제로 깎일 양 = amount와 현재 hp 중 작은 값
        // 2. hp에서 빼기
        // 3. 실제로 깎인 양 리턴
        if (amount <= 0 || isDead()) {
            return 0;
        }
        int actual = Math.min(amount, hp);
        hp -= actual;
        return actual;
    }

    // HP를 회복한다.
    //
    // 예) 최대 100, 현재 90인데 30 회복 -> HP 100, 리턴값 10
    // 죽은 캐릭터(hp 0)는 회복되지 않는다 -> 리턴값 0 (영구 사망 규칙)
    //
    // amount: 회복량
    // 리턴: 실제로 회복된 양
    public int heal(int amount) {
        // TODO(김대훈)
        if (amount <= 0 || isDead()) {
            return 0;
        }
        int actual = Math.min(amount, maxHp - hp);
        hp += actual;
        return actual;
    }

    // MP를 쓴다.
    //
    // cost: 쓸 MP
    // 리턴: MP가 충분해서 썼으면 true, 모자라면 false (이때 MP는 안 깎음)
    public boolean useMp(int cost) {
        // TODO(김대훈)
        if (cost < 0 || mp < cost) {
            return false;
        }
        mp -= cost;
        return true;
    }

    // MP를 회복한다. 최대 MP를 못 넘는다.
    // (자기 차례 시작할 때 +2, 휴식, 보상 등에서 씀)
    //
    // 리턴: 실제로 회복된 양
    public int restoreMp(int amount) {
        // TODO(김대훈)
        if (amount <= 0 || isDead()) {
            return 0;
        }
        int actual = Math.min(amount, maxMp - mp);
        mp += actual;
        return actual;
    }
    }

    // 상태이상을 건다.
    //
    // 같은 종류가 이미 걸려 있으면 새로 추가하지 않고(중첩 안 됨),
    // 남은 턴이 더 긴 쪽으로 바꾼다.
    // 예) 독 1턴 남았는데 독 3턴을 또 걸면 -> 독 3턴
    public void addStatus(StatusEffect effect) {
        // TODO(김대훈)
        if (effect == null || effect.isOver()) {
            return;
        }
        for (int i = 0; i < statuses.size(); i++) {
            StatusEffect existing = statuses.get(i);
            if (existing.getType() == effect.getType()) {
                if (effect.getRemainingTurns() > existing.getRemainingTurns()) {
                    statuses.set(i, effect);
                }
                return;
            }
        }
        statuses.add(effect);
    }

    // 해당 종류의 상태이상을 없앤다.
    // (정화 스킬, 해독 보상, 전투 끝날 때 기절/방어 지우기 등)
    public void removeStatus(StatusType type) {
        // TODO(김대훈)
        for (int i = 0; i < statuses.size(); i++) {
            if (statuses.get(i).getType() == type) {
                statuses.remove(i);
                return;
            }
        }
    }

    // 해당 상태이상이 걸려 있으면 true
    public boolean hasStatus(StatusType type) {
        for (StatusEffect s : statuses) {
            if (s.getType() == type) {
                return true;
            }
        }
        return false;
    }

    // HP가 0 이하면 죽은 것
    public boolean isDead() {
        return hp <= 0;
    }

    // 속도가 빠른 캐릭터가 앞으로 오게 비교한다.
    //
    // 수업 때 ComparableExample에서는 HP나 이름으로 비교했는데, 그걸 속도로 바꾼 것.
    // 이렇게 해두면 Collections.sort(캐릭터리스트) 한 줄로 턴 순서가 정해진다.
    //
    // 보통은 this.speed - other.speed 로 하면 작은 게 앞에 오는데,
    // 빠른(큰) 게 앞에 와야 하니까 반대로 other.speed - this.speed 로 썼다.
    @Override
    public int compareTo(GameCharacter other) {
        return other.speed - this.speed;
    }

    /* ---------------------------------------------------------------
     * 스탯 올리기. 레벨업(onLevelUp)과 보상(increaseStats)에서 쓴다.
     * protected라서 자식 클래스(PlayerCharacter, Warrior 등)에서만 부를 수 있다.
     * --------------------------------------------------------------- */

    // 최대 HP를 올린다. 살아있으면 현재 HP도 같은 만큼 오른다 (죽은 캐릭터가 살아나면 안 되니까)
    protected void addMaxHp(int amount) {
        maxHp += amount;
        if (!isDead()) {
            hp += amount;
        }
    }

    // 최대 MP를 올린다. 현재 MP도 같은 만큼 오른다
    protected void addMaxMp(int amount) {
        maxMp += amount;
        mp += amount;
    }

    protected void addAttack(int amount) {
        attack += amount;
    }

    protected void addDefense(int amount) {
        defense += amount;
    }

    protected void addSpeed(int amount) {
        speed += amount;
    }

    /* getters (화면에서 HP바, 스탯 표시할 때 씀) */

    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getMp() {
        return mp;
    }

    public int getMaxMp() {
        return maxMp;
    }

    public int getAttack() {
        return attack;
    }

    // 기본 방어력. 방어 상태(DEFEND)일 때 2배 하는 건 데미지 계산하는 쪽에서 처리한다.
    public int getDefense() {
        return defense;
    }

    public int getSpeed() {
        return speed;
    }

    // 걸려 있는 상태이상 리스트.
    // 화면에서는 읽기만 하고, 추가/삭제는 addStatus(), removeStatus()로만 할 것.
    public List<StatusEffect> getStatuses() {
        return statuses;
    }

    // 디버깅용. System.out.println(캐릭터) 하면 이렇게 찍힘 -> 전사 (HP 120/120, MP 20/20)
    @Override
    public String toString() {
        return name + " (HP " + hp + "/" + maxHp + ", MP " + mp + "/" + maxMp + ")";
    }
}
