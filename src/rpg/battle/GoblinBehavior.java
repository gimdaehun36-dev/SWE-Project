package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.Enemy;
import rpg.character.PlayerCharacter;
import rpg.character.Skill;
import rpg.character.StatusDamageSkill;
import rpg.character.StatusType;
import rpg.character.TargetType;

// 고블린 행동 패턴: 늘 HP가 최저인 아군을 공격함
//공격 타입: 70%로 일반 공격(공격력 x 1.0) 30%로 독 찌르기 (공격력 x 1.0 + 독 3턴)
public class GoblinBehavior implements EnemyBehavior {
    // 몬스터는 MP를 쓰지 않으므로 mpCost는 0이다
    private static final Skill POISON_STAB =
            new StatusDamageSkill("독 찌르기", 0, 1.0, TargetType.ONE_ENEMY, StatusType.POISON, 3, 0.8);

    @Override
    public Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng) {
        // 체력이 가장 적은 아군을 타겟으로 고정
        PlayerCharacter target = findLowestHpPlayer(players);
        if (rng.nextInt(100) < 70) {
            // 0 ~ 69 (70%): 일반 공격
            return new Action(ActionType.ATTACK, self, null, target);
        }
        // 70 ~ 99 (30%): 독 찌르기
        return new Action(ActionType.SKILL, self, POISON_STAB, target);
    }
    // 살아있는 아군 중 현재 HP가 가장 낮은 캐릭터 탐색(같다면 앞쪽 캐릭터부터)
    private PlayerCharacter findLowestHpPlayer(List<PlayerCharacter> players) {
        PlayerCharacter lowest = players.get(0);
        for (PlayerCharacter p : players) {
            if (p.getHp() < lowest.getHp()) {
                lowest = p;
            }
        }
        return lowest;
    }
}
