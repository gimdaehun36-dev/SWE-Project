package rpg.character;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rpg.battle.BattleEvent;
import rpg.battle.EventType;
// 아군 HP 회복 스킬
// 회복량 공식: 기본 회복량 + (시전자 레벨 x 레벨당 증가량)
// 최대 HP를 넘을 수 없고, 이미 죽은 아군(HP 0)은 회복되지 않는다
public class HealSkill implements Skill {
    private String name; // 스킬 이름
    private int mpCost; // 소모 MP
    private int baseHeal; // 기본 회복량
    private int healPerLevel; // 레벨 1당 추가 회복량
    private TargetType targetType; //대상 범위

    public HealSkill(String name, int mpCost, int baseHeal, int healPerLevel, TargetType targetType) {
        this.name = name;
        this.mpCost = mpCost;
        this.baseHeal = baseHeal;
        this.healPerLevel = healPerLevel;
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
        return "아군 1명의 HP를 " + baseHeal + " + 레벨 x " + healPerLevel + "만큼 회복";
    }

    @Override
    public List<BattleEvent> apply(GameCharacter user, List<GameCharacter> targets, Random rng) {
        List<BattleEvent> events = new ArrayList<>();
        int level = (user instanceof PlayerCharacter) ? ((PlayerCharacter) user).getLevel() : 1;
        int healAmount = baseHeal + level * healPerLevel;

        for (GameCharacter target : targets) {
            if (target == null || target.isDead()) {
                continue; // 죽은 아군은 부활 불가 (영구 사망 규칙)
            }
            int actual = target.heal(healAmount);
            events.add(new BattleEvent(
                    EventType.HEAL,
                    target.getName(),
                    actual,
                    target.getName() + "의 HP가 " + actual + " 회복되었다"
            ));
        }
        return events;
    }
}
