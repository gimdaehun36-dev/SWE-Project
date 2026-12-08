package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.HealSkill;
import rpg.character.DamageSkill;
import rpg.character.Enemy;
import rpg.character.PlayerCharacter;
import rpg.character.Skill;
import rpg.character.TargetType;

// 다크 메이지 행동 패턴: 20%로 일반 공격 (아군 1명 대상, 공격력 x 1.0)
// 50%: 단일 마법 (어둠의 화살 - 아군 1명, 공격력 x 1.3)
// 30%: 광역 마법 (어둠의 파동 - 아군 전체, 공격력 x 0.85)
// 체력이 깎인 다른 몬스터가 존재할 시: 30% 확률로 힐 추가

public class DarkMageBehavior implements EnemyBehavior {
    private static final Skill DARK_BOLT =
            new DamageSkill("어둠의 화살", 0, 1.3, TargetType.ONE_ENEMY);
    private static final Skill DARK_WAVE =
            new DamageSkill("어둠의 파동", 0, 0.85, TargetType.ALL_ENEMIES);
    // 몬스터 스킬은 MP 소모 없음 (mpCost = 0)
    private static final Skill DARK_HEAL =
            new HealSkill("어둠의 치유", 0, 20, 0, TargetType.ONE_ALLY);

   @Override
    public Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng) {
        // 1. 회복할 다른 몬스터가 있는지 확인 (체력이 깎인 동료 중 HP가 가장 낮은 대상)
        Enemy healTarget = findMostInjuredOtherAlly(self, allies);
        if (healTarget != null && rng.nextInt(100) < 30) {
            return new Action(ActionType.SKILL, self, DARK_HEAL, healTarget);
        }

        // 2. 회복하지 않으면 기존 공격 패턴 실행
        int roll = rng.nextInt(100); // 0 ~ 99
        if (roll < 50) {
            PlayerCharacter target = players.get(rng.nextInt(players.size()));
            return new Action(ActionType.SKILL, self, DARK_BOLT, target);
        } else if (roll < 80) {
            return new Action(ActionType.SKILL, self, DARK_WAVE, null);
        } else {
            PlayerCharacter target = players.get(rng.nextInt(players.size()));
            return new Action(ActionType.ATTACK, self, null, target);
        }
    }

    // 자기 자신을 제외하고, 살아있으면서 체력이 깎인 동료 몬스터 중 HP가 가장 낮은 대상을 찾는다.
    // 해당하는 동료가 없으면 null을 리턴한다.
    private Enemy findMostInjuredOtherAlly(Enemy self, List<Enemy> allies) {
        Enemy lowest = null;
        for (Enemy ally : allies) {
            // 자기 자신 제외, 이미 죽었거나 풀피인 동료 제외
            if (ally == self || ally.isDead() || ally.getHp() >= ally.getMaxHp()) {
                continue;
            }
            if (lowest == null || ally.getHp() < lowest.getHp()) {
                lowest = ally;
            }
        }
        return lowest;
    }
}
