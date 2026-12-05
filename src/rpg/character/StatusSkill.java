package rpg.character;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rpg.battle.BattleEvent;
import rpg.battle.EventType;

// 상태이상만 거는 스킬
// StatusDamageSkill과 달리 데미지는 없다
public class StatusSkill implements Skill {
    private String name;
    private int mpCost;
    private TargetType targetType;
    private StatusType statusType;
    private int statusTurns;
    private double chance;

    public StatusSkill(String name, int mpCost, TargetType targetType,
                       StatusType statusType, int statusTurns, double chance) {
        this.name = name;
        this.mpCost = mpCost;
        this.targetType = targetType;
        this.statusType = statusType;
        this.statusTurns = statusTurns;
        this.chance = chance;
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getMpCost() { return mpCost; }

    @Override
    public TargetType getTargetType() { return targetType; }

    @Override
    public String getDescription() {
        return "대상을 기절시킨다";
    }

    @Override
    public List<BattleEvent> apply(GameCharacter user, List<GameCharacter> targets, Random rng) {
        List<BattleEvent> events = new ArrayList<>();
        for (GameCharacter target : targets) {
            if (target == null || target.isDead()) {
                continue;
            }
            if (rng.nextDouble() < chance) {
                target.addStatus(new StatusEffect(statusType, statusTurns));
                String statusText = (statusType == StatusType.POISON) ? "독에 걸렸다" : "기절했다";
                events.add(new BattleEvent(
                        EventType.STATUS,
                        target.getName(),
                        statusTurns,
                        target.getName() + "이(가) " + statusText
                ));
            }
        }
        return events;
    }
}
