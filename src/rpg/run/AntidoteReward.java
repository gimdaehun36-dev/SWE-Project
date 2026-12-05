package rpg.run;

import java.util.List;

import rpg.character.PlayerCharacter;
import rpg.character.StatusType;

// 보상: 해독제
// 살아있는 아군 독 제거
// (독은 휴식으로도 안 풀려서 이 보상이나 힐러의 정화로만 없앨 수 있음)
public class AntidoteReward implements Reward {

    @Override
    public String getName() {
        return "해독제";
    }

    @Override
    public String getDescription() {
        return "독 제거";
    }

    @Override
    public void apply(List<PlayerCharacter> aliveMembers) {
        for (int i = 0; i < aliveMembers.size(); i++) {
            PlayerCharacter p = aliveMembers.get(i);
            p.removeStatus(StatusType.POISON);
        }
    }
}
