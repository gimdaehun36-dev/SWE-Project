package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.DamageSkill;
import rpg.character.Enemy;
import rpg.character.PlayerCharacter;
import rpg.character.Skill;
import rpg.character.TargetType;

// 다크 메이지 행동 패턴: 20%로 일반 공격 (아군 1명 대상, 공격력 x 1.0)
// 50%: 단일 마법 (어둠의 화살 - 아군 1명, 공격력 x 1.3)
// 30%: 광역 마법 (어둠의 파동 - 아군 전체, 공격력 x 0.85)

public class DarkMageBehavior implements EnemyBehavior {
    private static final Skill DARK_BOLT =
            new DamageSkill("어둠의 화살", 0, 1.3, TargetType.ONE_ENEMY);
    private static final Skill DARK_WAVE =
            new DamageSkill("어둠의 파동", 0, 0.85, TargetType.ALL_ENEMIES);
    // 몬스터 스킬은 MP 소모 없음 (mpCost = 0)

    @Override
    public Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng) {
        int roll = rng.nextInt(100);
        if (roll < 50) {
            // 0 ~ 49 (50%): 아군 1명에게 단일 마법
            PlayerCharacter target = players.get(rng.nextInt(players.size()));
            return new Action(ActionType.SKILL, self, DARK_BOLT, target);
        } else if (roll < 80) {
            // 50 ~ 79 (30%): 광역 마법 -> target을 null로 처리
            return new Action(ActionType.SKILL, self, DARK_WAVE, null);
        } else {
            // 80 ~ 99 (20%): 아군 1명에게 일반 공격
            PlayerCharacter target = players.get(rng.nextInt(players.size()));
            return new Action(ActionType.ATTACK, self, null, target);
        }
    }
}
