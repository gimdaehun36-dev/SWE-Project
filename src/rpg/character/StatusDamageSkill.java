package rpg.character;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rpg.battle.BattleEvent;
import rpg.battle.DamageCalculator;
import rpg.battle.EventType;

// 독, 기절 등 상태이상 관련 스킬들

public class StatusDamageSkill implements Skill {
    private String name; // 스킬 이름
    private int mpCost; // 소모 MP
    private double multiplier; // 공격력 배율
    private TargetType targetType; // 대상 범위
    private StatusType statusType; // 부여할 상태이상 종류
    private int statusTurns; // 상태이상 지속 턴 수
    private double statusChance; // 발동 확률
    private String description; // 설명 문구

    public StatusDamageSkill(String name, int mpCost, double multiplier, TargetType targetType,
                             StatusType statusType, int statusTurns, double statusChance) {
        this.name = name;
        this.mpCost = mpCost;
        this.multiplier = multiplier;
        this.targetType = targetType;
        this.statusType = statusType;
        this.statusTurns = statusTurns;
        this.statusChance = statusChance;

        String statusKorean = (statusType == StatusType.POISON) ? "독" : "기절";
        String chanceText = (statusChance >= 1.0)
                ? statusKorean + " " + statusTurns + "턴"
                : ((int) Math.round(statusChance * 100)) + "% 확률로 " + statusKorean + " " + statusTurns + "턴";
        this.description = "적 1명에게 공격력 x" + multiplier + " 데미지, " + chanceText;
    }

    @Override
    public String getName() { return name; }

    @Override
    public int getMpCost() { return mpCost; }

    @Override
    public TargetType getTargetType() { return targetType; }

    @Override
    public String getDescription() { return description; }

    @Override
    public List<BattleEvent> apply(GameCharacter user, List<GameCharacter> targets, Random rng) {
        List<BattleEvent> events = new ArrayList<>();
        for (GameCharacter target : targets) {
            if (target == null || target.isDead()) {
                continue;
            }
            // 1단계: 데미지 계산 및 적용
            int damage = DamageCalculator.calculate(user, target, multiplier, rng);
            int actual = target.takeDamage(damage);
            events.add(new BattleEvent(
                    EventType.DAMAGE,
                    target.getName(),
                    actual,
                    target.getName() + "에게 " + actual + " 데미지"
            ));
            
            // 2단계: 살아남은 대상에게만 확률(rng.nextDouble() < statusChance)로 상태이상 부여
            if (!target.isDead() && rng.nextDouble() < statusChance) {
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
