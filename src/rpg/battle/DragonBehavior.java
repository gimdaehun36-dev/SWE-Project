package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.DamageSkill;
import rpg.character.Enemy;
import rpg.character.PlayerCharacter;
import rpg.character.Skill;
import rpg.character.StatusSkill;
import rpg.character.StatusType;
import rpg.character.TargetType;
// 10층 보스 드래곤 행동 패턴:
// 평상시 (HP 30% 초과):
//  - 50%: 물기 (아군 1명, 공격력 x 1.2)
//  - 30%: 화염 브레스 (아군 전체, 공격력 x 1.0)
//  - 20%: 포효 (아군 1명, 기절 1턴)
// 2페이즈(HP 30% 이하):
//  - 47%: 화염 브레스 (비중 증가)
//  - 30%: 물기
//  - 20%: 포효
//  -  3%: 레이저
public class DragonBehavior implements EnemyBehavior {

    private static final Skill BITE =
            new DamageSkill("물기", 0, 1.2, TargetType.ONE_ENEMY);
    private static final Skill BREATH =
            new DamageSkill("화염 브레스", 0, 1.0, TargetType.ALL_ENEMIES);
    private static final Skill ROAR =
            new StatusSkill("포효", 0, TargetType.ONE_ENEMY, StatusType.STUN, 1, 1.0);
    private static final Skill LASER =
            new DamageSkill("레이저 발사!", 0, 5.0, TargetType.ONE_ENEMY);

    @Override
    public Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng) {
        int roll = rng.nextInt(100); // 0 ~ 99

        // 부동소수점 오차를 피하기 위해 정수 곱셈으로 HP 30% 이하 여부 판별
        boolean lowHp = self.getHp() * 100 <= self.getMaxHp() * 30;
        PlayerCharacter randomTarget = players.get(rng.nextInt(players.size()));

        if (lowHp) {
            // HP 30% 이하: 브레스 50% / 물기 30% / 포효 20%
            if (roll < 47) {
                // 전체 공격 스킬은 target = null (BattleEngine이 생존 아군 전체로 해석)
                return new Action(ActionType.SKILL, self, BREATH, null);
            } else if (roll < 77) {
                return new Action(ActionType.SKILL, self, BITE, randomTarget);
            } else if (roll < 97) {
                return new Action(ActionType.SKILL, self, ROAR, randomTarget);
            } else {
                return new Action(ActionType.SKILL, self, LASER, randomTarget);
            }
        } else {
            // 평소: 물기 50% / 브레스 30% / 포효 20%
            if (roll < 50) {
                return new Action(ActionType.SKILL, self, BITE, randomTarget);
            } else if (roll < 80) {
                return new Action(ActionType.SKILL, self, BREATH, null);
            } else {
                return new Action(ActionType.SKILL, self, ROAR, randomTarget);
            }
        }
    }
}
