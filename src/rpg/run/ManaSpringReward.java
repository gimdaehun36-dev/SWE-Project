package rpg.run;

import java.util.List;

import rpg.character.PlayerCharacter;

// 보상: 마나 샘
// 살아있는 아군 MP를 전부 회복
public class ManaSpringReward implements Reward {

    @Override
    public String getName() {
        return "마나 샘";
    }

    @Override
    public String getDescription() {
        return "MP를 전부 회복";
    }

    @Override
    public void apply(List<PlayerCharacter> aliveMembers) {
        for (int i = 0; i < aliveMembers.size(); i++) {
            PlayerCharacter p = aliveMembers.get(i);
            // 최대 MP만큼 회복하면 꽉 참 (최대치는 넘지 않음)
            p.restoreMp(p.getMaxMp());
        }
    }
}
