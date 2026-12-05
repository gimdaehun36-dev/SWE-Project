package rpg.character;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rpg.battle.BattleEvent;
import rpg.battle.DamageCalculator;
import rpg.battle.EventType;

// 순수 공격 스킬 모음
public class DamageSkill implements Skill {
    private String name;
    private int mpCost;
    private double multiplier;
    private TargetType targetType;
    private String description;

    public DamageSkill(String name, int mpCost, double multiplier, TargetType targetType) {
        this.name = name;
        this.mpCost = mpCost;
        this.multiplier = multiplier;
        this.targetType = targetType;
        String targetText = (targetType == TargetType.ALL_ENEMIES) ? "적 전체" : "적 1명";
        this.description = targetText + "에게 공격력 x" + multiplier + " 데미지";
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getMpCost() { return mpCost; }

    @Override
    public TargetType getTargetType() { return targetType; }

    @Override
    public String getDescription() { return description; }
    // 지정된 대상들에게 배율 데미지를 입히고 DAMAGE 이벤트 리스트를 돌려준다.

    @Override
    public List<BattleEvent> apply(GameCharacter user, List<GameCharacter> targets, Random rng) {
        List<BattleEvent> events = new ArrayList<>();
        for (GameCharacter target : targets) {
            if (target == null || target.isDead()) {
                continue; // 이미 죽었거나 잘못된 대상은 건너뛴다
            }
            // 명세서 3번 데미지 공식(방어 태세 2배, 0.9~1.1 랜덤, 최소 1) 적용
            int damage = DamageCalculator.calculate(user, target, multiplier, rng);
            int actual = target.takeDamage(damage);
            events.add(new BattleEvent(
                    EventType.DAMAGE,
                    target.getName(),
                    actual,
                    target.getName() + "에게 " + actual + " 데미지"
            ));
        }
        return events;
    }
}
