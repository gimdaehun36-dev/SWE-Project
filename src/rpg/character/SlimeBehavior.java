package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.Enemy;
import rpg.character.PlayerCharacter;
// 슬라임 행동 패턴: 무조건 생존 아군 중 하나에게 일반 공격
public class SlimeBehavior implements EnemyBehavior {
    @Override
    public Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng) {
        // 생존한 아군 중 무작위로 하나 선택
        PlayerCharacter target = players.get(rng.nextInt(players.size()));
        return new Action(ActionType.ATTACK, self, null, target);
    }
}
