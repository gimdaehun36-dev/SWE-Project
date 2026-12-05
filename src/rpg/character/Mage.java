package rpg.character;

// 마법사 (Mage) - MP가 많고 스킬 데미지가 제일 셈. 대신 HP, 방어력이 낮음
//
// 수치는 명세서 3번 직업 표 기준. 밸런스 바꿀 때는 명세서 표도 같이 고칠 것.
//
// 스킬
//   파이어볼  MP 8   적 1명    공격력 x 2.2
//   블리자드  MP 16  적 전체   공격력 x 1.4
public class Mage extends PlayerCharacter {

    // name: 화면에 나올 이름 (보통 "마법사")
    public Mage(String name) {
        // 부모 생성자에 기본 스탯을 넘긴다. 순서: 이름, HP, MP, 공격, 방어, 속도
        super(name, 70, 60, 10, 4, 10);
        // TODO(김대훈) 스킬 2개를 skills 리스트에 추가
        // 예) skills.add(new DamageSkill("강타", 6, 1.6, TargetType.ONE_ENEMY));
        skills.add(new DamageSkill("파이어볼", 8, 2.2, TargetType.ONE_ENEMY));
        skills.add(new DamageSkill("블리자드", 16, 1.4, TargetType.ALL_ENEMIES));
    }

    // 레벨업할 때 오르는 스탯: HP, MP, 공격, 방어, 속도 순서로 +6, 6, 3, 1, 1
    @Override
    protected void onLevelUp() {
        // TODO(김대훈)
        // addMaxHp(6); addMaxMp(6); addAttack(3); addDefense(1); addSpeed(1);
        addMaxHp(6);
        addMaxMp(6);
        addAttack(3);
        addDefense(1);
        addSpeed(1);
    }
}
