package rpg.character;

// 전사 (Warrior) - HP와 방어력이 높아서 앞에서 버티는 역할
//
// 수치는 명세서 3번 직업 표 기준. 밸런스 바꿀 때는 명세서 표도 같이 고칠 것.
//
// 스킬
//   강타      MP 6   적 1명    공격력 x 1.6
//   휩쓸기    MP 10  적 전체   공격력 x 0.8
public class Warrior extends PlayerCharacter {

    // name: 화면에 나올 이름 (보통 "전사")
    public Warrior(String name) {
        // 부모 생성자에 기본 스탯을 넘긴다. 순서: 이름, HP, MP, 공격, 방어, 속도
        super(name, 120, 20, 18, 10, 8);
        // TODO(김대훈) 스킬 2개를 skills 리스트에 추가
        // 예) skills.add(new DamageSkill("강타", 6, 1.6, TargetType.ONE_ENEMY));
        skills.add(new DamageSkill("강타", 6, 1.6, TargetType.ONE_ENEMY));
        skills.add(new DamageSkill("휩쓸기", 10, 0.8, TargetType.ALL_ENEMIES));
    }

    // 레벨업할 때 오르는 스탯: HP, MP, 공격, 방어, 속도 순서로 +12, 2, 3, 2, 1
    @Override
    protected void onLevelUp() {
        // TODO(김대훈)
        // addMaxHp(12); addMaxMp(2); addAttack(3); addDefense(2); addSpeed(1);
        addMaxHp(12);
        addMaxMp(2);
        addAttack(3);
        addDefense(2);
        addSpeed(1);
    }
}
