package rpg.character;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rpg.battle.BattleEvent;
import rpg.battle.EventType;

// 아군 상태이상 해제 스킬
// 독, 기절 등만 해제하고 방어(StatusType.DEFEND)는 해제하면 안 됨!
public class CleanseSkill implements Skill {
    private String name; // 스킬 이름
    private int mpCost; // 소모 MP
    private TargetType targetType; // 대상 범위 (ONE_ALLY)

    public CleanseSkill(String name, int mpCost, TargetType targetType) {
        this.name = name;
        this.mpCost = mpCost;
        this.targetType = targetType;
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getMpCost() { return mpCost; }

    @Override
    public TargetType getTargetType() { return targetType; }

    @Override
    public String getDescription() {
        return "아군 1명의 독과 기절 상태를 해제";
    }
    
    // 대상에게 독이나 기절이 걸려 있으면 모두 제거하고 STATUS 이벤트를 남긴다.
    @Override
    public List<BattleEvent> apply(GameCharacter user, List<GameCharacter> targets, Random rng) {
        List<BattleEvent> events = new ArrayList<>();
        for (GameCharacter target : targets) {
            if (target == null || target.isDead()) {
                continue;
            }
            // 실제로 해제할 상태이상이 있었는지 먼저 기록
            boolean removedPoison = target.hasStatus(StatusType.POISON);
            boolean removedStun = target.hasStatus(StatusType.STUN);

            if (removedPoison) {
                target.removeStatus(StatusType.POISON);
            }
            if (removedStun) {
                target.removeStatus(StatusType.STUN);
            }

            if (removedPoison || removedStun) {
                events.add(new BattleEvent(
                        EventType.STATUS,
                        target.getName(),
                        0,
                        target.getName() + "의 상태이상이 정화되었다"
                ));
            } else {
                events.add(new BattleEvent(
                        EventType.STATUS,
                        target.getName(),
                        0,
                        target.getName() + "에게는 해제할 상태이상이 없다"
                ));
            }
        }
        return events;
    }
}
