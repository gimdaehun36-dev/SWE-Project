package rpg.battle;

import java.util.Random;

import rpg.character.GameCharacter;
import rpg.character.StatusType;

public class DamageCalculator {
  // 데미지 = 공격력 x 배율 - 상대 방어력/2
  // 상대가 방어 상태면 방어력은 2배로 적용
  public static int calculate(GameCharacter attacker, GameCharacter target, double multiplier, Random rng) {
        int defense = target.getDefense();
        if (target.hasStatus(StatusType.DEFEND)) {
            defense *= 2;
        }
        double base = attacker.getAttack() * multiplier - (defense / 2.0);
        double randomFactor = 0.9 + (rng.nextDouble() * 0.2);
        int damage = (int) Math.round(base * randomFactor);
        return Math.max(1, damage);
    }
}
