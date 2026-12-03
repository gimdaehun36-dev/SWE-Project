package rpg.battle;

// 전투 중에 일어난 일의 종류. BattleEvent 안에 들어간다.
//
// 화면(양원근)은 이 값을 보고 무엇을 할지 정한다.
//  예) DAMAGE면 그 캐릭터 HP바를 줄이고 빨갛게 깜빡이기
//      DEATH면 그 캐릭터를 회색으로 바꾸기
//  로그에는 종류와 상관없이 BattleEvent.getMessage()를 그대로 찍으면 된다.
public enum EventType {
    TURN_START, // 누군가의 차례가 시작됨. message 예: "전사의 차례"
    ATTACK,     // 일반 공격을 함. 실제 데미지는 바로 뒤에 오는 DAMAGE 이벤트에 있음
    SKILL,      // 스킬을 씀. message 예: "마법사의 파이어볼!", amount = 쓴 MP
    DAMAGE,     // 데미지를 받음. targetName = 맞은 캐릭터, amount = 데미지
    HEAL,       // 회복함. targetName = 회복한 캐릭터, amount = 회복량
    STATUS,     // 상태이상 관련 전부: 걸림, 풀림, 독 데미지, 기절해서 쉼, 방어 등
    DEATH,      // 죽음. targetName = 죽은 캐릭터
    BATTLE_END  // 전투가 끝남. message 예: "승리!" 또는 "전멸..."
}
