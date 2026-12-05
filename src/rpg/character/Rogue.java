package rpg.character;

// 도적 (Rogue) - 속도가 제일 빨라서 먼저 행동함. 독과 기절을 거는 역할
//
// 수치는 명세서 3번 직업 표 기준. 밸런스 바꿀 때는 명세서 표도 같이 고칠 것.
//
// 스킬
//   독칼        MP 6   적 1명  공격력 x 1.0 + 독 3턴
//   급소 찌르기 MP 10  적 1명  공격력 x 1.3, 30% 확률로 기절 1턴
public class Rogue extends PlayerCharacter {

    // name: 화면에 나올 이름 (보통 "도적")
    public Rogue(String name) {
        // 부모 생성자에 기본 스탯을 넘긴다. 순서: 이름, HP, MP, 공격, 방어, 속도
        super(name, 85, 30, 14, 6, 15);

        // TODO(김대훈) 스킬 2개를 skills 리스트에 추가
        // 예) skills.add(new DamageSkill("강타", 6, 1.6, TargetType.ONE_ENEMY));
        skills.add(new StatusDamageSkill("독칼", 6, 1.0, TargetType.ONE_ENEMY, StatusType.POISON, 3, 1.0));
        skills.add(new StatusDamageSkill("급소 찌르기", 10, 1.3, TargetType.ONE_ENEMY, StatusType.STUN, 1, 0.3));
    }

    // 레벨업할 때 오르는 스탯: HP, MP, 공격, 방어, 속도 순서로 +8, 3, 2, 1, 2
    @Override
    protected void onLevelUp() {
        // TODO(김대훈)
        // addMaxHp(8); addMaxMp(3); addAttack(2); addDefense(1); addSpeed(2);
        addMaxHp(8);
        addMaxMp(3);
        addAttack(2);
        addDefense(1);
        addSpeed(2);
    }
}
