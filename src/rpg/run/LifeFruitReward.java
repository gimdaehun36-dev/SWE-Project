package rpg.run;

import java.util.List;

import rpg.character.PlayerCharacter;

// 보상: 생명의 열매
// 살아있는 아군 최대 HP +10 (현재 HP도 +10)
public class LifeFruitReward implements Reward {

    @Override
    public String getName() {
        return "생명의 열매";
    }

    @Override
    public String getDescription() {
        return "최대 HP +10";
    }

    @Override
    public void apply(List<PlayerCharacter> aliveMembers) {
        for (int i = 0; i < aliveMembers.size(); i++) {
            PlayerCharacter p = aliveMembers.get(i);
            p.increaseStats(10, 0, 0); // 최대HP, 공격, 방어 순서
        }
    }
}
