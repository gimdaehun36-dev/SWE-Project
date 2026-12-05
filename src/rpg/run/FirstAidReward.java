package rpg.run;

import java.util.List;

import rpg.character.PlayerCharacter;

// 보상: 응급 처치
// 살아있는 아군 HP를 최대 HP의 25%만큼 회복
public class FirstAidReward implements Reward {

    @Override
    public String getName() {
        return "응급 처치";
    }

    @Override
    public String getDescription() {
        return "HP 25% 회복";
    }

    @Override
    public void apply(List<PlayerCharacter> aliveMembers) {
        for (int i = 0; i < aliveMembers.size(); i++) {
            PlayerCharacter p = aliveMembers.get(i);
            int amount = p.getMaxHp() * 25 / 100;
            p.heal(amount);
        }
    }
}
