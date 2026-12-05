package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.Enemy;
import rpg.character.PlayerCharacter;

// 해골 병사 행동 패턴: 80%로 살아있는 아군 중 무작위 1명에게 일반 공격
// 20%로 방어-> 다음 자신 턴까지 방어력 2배
public class SkeletonBehavior implements EnemyBehavior {
    @Override
    public Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng) {
        if (rng.nextInt(100) < 80) {
            // 0 ~ 79 (80%): 일반 공격
            PlayerCharacter target = players.get(rng.nextInt(players.size()));
            return new Action(ActionType.ATTACK, self, null, target);
        }
        // 80 ~ 99 (20%): 방어 (스킬, 대상 모두 null)
        return new Action(ActionType.DEFEND, self, null, null);
    }
}
