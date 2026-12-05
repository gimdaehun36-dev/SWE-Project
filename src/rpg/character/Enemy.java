package rpg.character;

import rpg.battle.EnemyBehavior;
import rpg.battle.SlimeBehavior;
import rpg.battle.GoblinBehavior;
import rpg.battle.SkeletonBehavior;
import rpg.battle.DarkMageBehavior;
import rpg.battle.DragonBehavior;

// 몬스터. (김대훈 담당)
//
// 몬스터는 종류(EnemyType)만 다르고 클래스는 이거 하나다.
// 수치는 EnemyType에서 가져오고, 행동 방식은 EnemyBehavior가 정한다.
//
// 만드는 예)
//   new Enemy(EnemyType.SLIME, "슬라임 A")
//   new Enemy(EnemyType.SLIME, "슬라임 B")
//  같은 몬스터가 여러 마리면 이름을 다르게 해야 화면에서 구분이 된다.
//  (BattleEvent가 이름으로 대상을 알려주기 때문)
public class Enemy extends GameCharacter {
    private EnemyType type;         // 무슨 몬스터인지
    private EnemyBehavior behavior; // 자기 차례에 뭘 할지 정하는 규칙

    // type: 몬스터 종류 (수치는 여기서 가져옴)
    // name: 화면에 나올 이름. 같은 종류가 여러 마리면 "슬라임 A", "슬라임 B"처럼
    public Enemy(EnemyType type, String name) {
        // 몬스터는 MP를 안 써서 최대 MP는 0
        super(name, type.getHp(), 0, type.getAttack(), type.getDefense(), type.getSpeed());
        this.type = type;

        // TODO(김대훈) type에 맞는 behavior 넣기
        // 예) switch (type) {
        //         case SLIME:  behavior = new SlimeBehavior(); break;
        //         case GOBLIN: behavior = new GoblinBehavior(); break;
        //         ...
        //     }
        switch (type) {
            case SLIME:
                this.behavior = new SlimeBehavior();
                break;
            case GOBLIN:
                this.behavior = new GoblinBehavior();
                break;
            case SKELETON:
                this.behavior = new SkeletonBehavior();
                break;
            case DARK_MAGE:
                this.behavior = new DarkMageBehavior();
                break;
            case DRAGON:
                this.behavior = new DragonBehavior();
                break;
            default:
                this.behavior = new SlimeBehavior();
                break;
        }
    }

    // 몬스터니까 항상 false
    @Override
    public boolean isPlayerSide() {
        return false;
    }

    public EnemyType getType() {
        return type;
    }

    // BattleEngine이 몬스터 차례에 getBehavior().decide(...)로 행동을 정한다
    public EnemyBehavior getBehavior() {
        return behavior;
    }

    // 잡았을 때 주는 경험치
    public int getExpReward() {
        return type.getExp();
    }
}
