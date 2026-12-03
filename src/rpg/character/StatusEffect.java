package rpg.character;

// 캐릭터에 붙어 있는 상태이상 하나.
//
// 예) new StatusEffect(StatusType.POISON, 3)  -> 독 3턴
//
// GameCharacter가 List<StatusEffect>로 여러 개를 들고 있다.
// 자기 차례가 지날 때마다 decrease()로 1씩 줄이고, isOver()가 true가 되면 리스트에서 뺀다.
public class StatusEffect {
    private StatusType type;     // 무슨 상태인지
    private int remainingTurns;  // 남은 턴 수

    // type: 상태 종류
    // turns: 몇 턴 동안 지속되는지
    public StatusEffect(StatusType type, int turns) {
        this.type = type;
        this.remainingTurns = turns;
    }

    public StatusType getType() {
        return type;
    }

    // 화면에서 "독(2)" 처럼 남은 턴을 보여줄 때도 씀
    public int getRemainingTurns() {
        return remainingTurns;
    }

    // 그 캐릭터의 차례가 한 번 지날 때마다 호출해서 남은 턴을 1 줄인다
    public void decrease() {
        remainingTurns--;
    }

    // 남은 턴이 0 이하면 끝난 상태 -> 리스트에서 빼야 함
    public boolean isOver() {
        return remainingTurns <= 0;
    }
}
