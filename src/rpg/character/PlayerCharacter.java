package rpg.character;

import java.util.ArrayList;
import java.util.List;

// 아군 캐릭터의 부모 클래스. (김대훈 담당)
//
// 몬스터에는 없는 레벨, 경험치, 스킬을 가진다.
// abstract라서 직접 new 못 하고 Warrior, Mage, Healer, Rogue로 만든다.
//
// [왜 직업은 상속으로 했나] (명세서 6번)
//  직업마다 레벨업할 때 오르는 스탯이 다르다.
//  onLevelUp()을 abstract로 두면 새 직업을 만들 때 이걸 안 만들면 컴파일 에러가 나서 빠뜨릴 일이 없다.
//  (반대로 몬스터는 수치만 다르고 하는 일이 같아서 상속 대신 EnemyType enum으로 구분했다)
public abstract class PlayerCharacter extends GameCharacter {
    private int level = 1; // 레벨. 1부터 시작
    private int exp = 0;   // 현재 레벨에서 모은 경험치
    protected List<Skill> skills = new ArrayList<>(); // 가진 스킬. 자식 클래스 생성자에서 add 함

    public PlayerCharacter(String name, int maxHp, int maxMp, int attack, int defense, int speed) {
        super(name, maxHp, maxMp, attack, defense, speed);
    }

    // 아군이니까 항상 true
    @Override
    public boolean isPlayerSide() {
        return true;
    }

    // 레벨이 1 오를 때 스탯을 올린다. 직업마다 다르게 구현한다. (명세서 3번)
    // 안에서 addMaxHp(), addMaxMp(), addAttack(), addDefense(), addSpeed()를 부르면 된다.
    protected abstract void onLevelUp();

    // 경험치를 받는다. 필요한 만큼 모이면 레벨업한다.
    //
    // 다음 레벨까지 필요한 경험치 = 20 x 현재 레벨
    //  예) 레벨 1에서 25 받음 -> 20 써서 레벨 2, 남은 경험치 5
    //  경험치를 많이 받으면 한 번에 여러 레벨이 오를 수도 있다 (while문 사용)
    //
    // amount: 받는 경험치
    // 리턴: 이번에 오른 레벨 수 (0이면 레벨업 안 함)
    public int gainExp(int amount) {
        // TODO(김대훈)
        // exp += amount;
        // while (exp >= getExpToNextLevel()) {
        //     exp -= getExpToNextLevel();
        //     level++;
        //     onLevelUp();
        //     오른 레벨 수 +1
        // }
        if (amount <= 0) {
            return 0;
        }
        int leveledUp = 0;
        exp += amount;
        while (exp >= getExpToNextLevel()) {
            exp -= getExpToNextLevel();
            level++;
            onLevelUp();
            leveledUp++;
        }
        return leveledUp;
    }

    // 다음 레벨까지 필요한 경험치. 화면에서 경험치 바 그릴 때도 씀
    public int getExpToNextLevel() {
        return 20 * level;
    }

    // 보상으로 스탯을 올릴 때 쓴다. (양원근이 Reward 구현할 때 사용)
    // 예) 숫돌 보상: increaseStats(0, 2, 0)  -> 공격력 +2
    //     생명의 열매: increaseStats(10, 0, 0) -> 최대 HP +10
    public void increaseStats(int maxHp, int attack, int defense) {
        addMaxHp(maxHp);
        addAttack(attack);
        addDefense(defense);
    }

    public int getLevel() {
        return level;
    }

    public int getExp() {
        return exp;
    }

    // 가진 스킬 전부. MP 부족한 것까지 포함 (지금 쓸 수 있는 것만 필요하면 BattleEngine.getUsableSkills())
    public List<Skill> getSkills() {
        return skills;
    }
}
