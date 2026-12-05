package rpg.run;

import java.util.List;

import rpg.character.PlayerCharacter;

// 보상: 방패 보강
// 살아있는 아군 방어력 +2
public class ShieldReward implements Reward {

    @Override
    public String getName() {
        return "방패 보강";
    }

    @Override
    public String getDescription() {
        return "방어력 +2";
    }

    @Override
    public void apply(List<PlayerCharacter> aliveMembers) {
        for (int i = 0; i < aliveMembers.size(); i++) {
            PlayerCharacter p = aliveMembers.get(i);
            p.increaseStats(0, 0, 2); // 최대HP, 공격, 방어 순서
        }
    }
}
