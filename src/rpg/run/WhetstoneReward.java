package rpg.run;

import java.util.List;

import rpg.character.PlayerCharacter;

// 보상: 숫돌
// 살아있는 아군 공격력 +2
public class WhetstoneReward implements Reward {

    @Override
    public String getName() {
        return "숫돌";
    }

    @Override
    public String getDescription() {
        return "공격력 +2";
    }

    @Override
    public void apply(List<PlayerCharacter> aliveMembers) {
        for (int i = 0; i < aliveMembers.size(); i++) {
            PlayerCharacter p = aliveMembers.get(i);
            p.increaseStats(0, 2, 0); // 최대HP, 공격, 방어 순서
        }
    }
}
