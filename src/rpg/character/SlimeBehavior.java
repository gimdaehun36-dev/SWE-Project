package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.Enemy;
import rpg.character.PlayerCharacter;

public class SlimeBehavior implements EnemyBehavior {
    @Override
    public Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng) {
        PlayerCharacter target = players.get(rng.nextInt(players.size()));
        return new Action(ActionType.ATTACK, self, null, target);
    }
}
