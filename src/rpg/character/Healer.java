package rpg.character;

// 힐러 (Healer) - 아군을 회복하고 독, 기절을 풀어줌. 죽은 아군은 못 살림
//
// 수치는 명세서 3번 직업 표 기준. 밸런스 바꿀 때는 명세서 표도 같이 고칠 것.
//
// 스킬
//   힐        MP 8   아군 1명  HP를 25 + 레벨 x 3 만큼 회복
//   정화      MP 6   아군 1명  독, 기절 해제
public class Healer extends PlayerCharacter {

    // name: 화면에 나올 이름 (보통 "힐러")
    public Healer(String name) {
        // 부모 생성자에 기본 스탯을 넘긴다. 순서: 이름, HP, MP, 공격, 방어, 속도
        super(name, 80, 50, 8, 6, 9);

        // TODO(김대훈) 스킬 2개를 skills 리스트에 추가
        // 예) skills.add(new DamageSkill("강타", 6, 1.6, TargetType.ONE_ENEMY));
        skills.add(new HealSkill("힐", 8, 25, 3, TargetType.ONE_ALLY));
        skills.add(new CleanseSkill("정화", 6, TargetType.ONE_ALLY));
    }

    // 레벨업할 때 오르는 스탯: HP, MP, 공격, 방어, 속도 순서로 +8, 5, 1, 1, 1
    @Override
    protected void onLevelUp() {
        // TODO(김대훈)
        // addMaxHp(8); addMaxMp(5); addAttack(1); addDefense(1); addSpeed(1);
        addMaxHp(8);
        addMaxMp(5);
        addAttack(1);
        addDefense(1);
        addSpeed(1);
    }
}
