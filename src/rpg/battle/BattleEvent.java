package rpg.battle;

// 전투 중에 일어난 일 "하나"를 담는 객체.
//
// [왜 필요한가]
//  전투 코드(김대훈)가 화면 코드(양원근)를 직접 부르지 않게 하려고 만들었다. (명세서 6번 참고)
//  전투 코드는 계산만 하고 "무슨 일이 있었는지"를 BattleEvent 리스트로 돌려주고,
//  화면은 그 리스트를 받아서 순서대로 보여주기만 한다.
//
// [예시] 마법사가 고블린에게 파이어볼을 써서 고블린이 죽으면 이런 리스트가 나온다.
//   SKILL      null    8   "마법사의 파이어볼!"
//   DAMAGE     고블린  26  "고블린에게 26 데미지"
//   DEATH      고블린  0   "고블린이 쓰러졌다"
//
// 만든 다음에는 값이 안 바뀐다 (setter 없음).
public class BattleEvent {
    private EventType type;    // 어떤 종류의 일인지
    private String targetName; // 영향을 받은 캐릭터 이름. 해당 없으면 null
    private int amount;        // 데미지, 회복량, 쓴 MP 같은 숫자. 해당 없으면 0
    private String message;    // 전투 로그에 그대로 찍을 한국어 문장

    // type: 이벤트 종류
    // targetName: 영향을 받은 캐릭터 이름 (없으면 null)
    // amount: 관련 숫자 (없으면 0)
    // message: 로그에 찍을 문장
    public BattleEvent(EventType type, String targetName, int amount, String message) {
        this.type = type;
        this.targetName = targetName;
        this.amount = amount;
        this.message = message;
    }

    public EventType getType() {
        return type;
    }

    // 화면에서 어느 캐릭터의 HP바를 바꿀지 찾을 때 쓴다. 없으면 null
    public String getTargetName() {
        return targetName;
    }

    public int getAmount() {
        return amount;
    }

    // 전투 로그에 그대로 찍을 문장 (예: "전사의 강타! 고블린에게 28 데미지")
    public String getMessage() {
        return message;
    }
}
