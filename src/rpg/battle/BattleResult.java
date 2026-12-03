package rpg.battle;

import java.util.List;

import rpg.character.PlayerCharacter;

// 전투 한 번이 끝난 뒤의 결과.
//
// BattleEngine.getResult()가 만들어서 돌려주고,
// Run.finishBattle(result)이 받아서 다음에 뭘 할지(보상, 게임오버 등) 정한다.
//
// 경험치와 레벨업은 BattleEngine이 이미 캐릭터에 적용해 놓은 상태다.
// 여기 있는 exp는 화면에 "경험치 +12" 같은 걸 보여주기 위한 정보일 뿐이다.
public class BattleResult {
    private boolean victory;                 // 이겼으면 true, 전멸했으면 false
    private List<PlayerCharacter> survivors; // 살아남은 아군
    private int exp;                         // 살아남은 사람 1명이 받은 경험치

    public BattleResult(boolean victory, List<PlayerCharacter> survivors, int exp) {
        this.victory = victory;
        this.survivors = survivors;
        this.exp = exp;
    }

    public boolean isVictory() {
        return victory;
    }

    public List<PlayerCharacter> getSurvivors() {
        return survivors;
    }

    // 살아남은 사람 1명이 받은 경험치 (잡은 적 경험치 합 / 살아남은 사람 수)
    public int getExp() {
        return exp;
    }
}
