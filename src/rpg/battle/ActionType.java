package rpg.battle;

// 캐릭터가 자기 차례에 할 수 있는 행동의 종류.
// Action 객체 안에 들어간다.
public enum ActionType {
    ATTACK, // 일반 공격. MP 안 씀. 적 1명에게 공격력 x 1.0 데미지
    SKILL,  // 스킬 사용. MP 씀. 어떤 스킬인지는 Action.getSkill()로 확인
    DEFEND  // 방어. 다음 자기 차례가 올 때까지 방어력 2배 (StatusType.DEFEND 상태를 붙이면 됨)
}
