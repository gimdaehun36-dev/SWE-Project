package rpg.character;

import java.util.List;
import java.util.Random;

import rpg.battle.BattleEvent;

// 모든 스킬이 구현하는 인터페이스. (김대훈 담당)
//
// [왜 인터페이스로 만들었나] (명세서 6번)
//  수업 과제 때는 Mage에 castSpell(), Healer에 회복 메소드가 따로 있어서
//  전투 코드에서 "마법사면 castSpell, 힐러면 heal" 하고 직업마다 if문을 써야 했다.
//  모든 스킬이 이 인터페이스를 구현하면 전투 코드는 skill.apply()만 부르면 된다.
//  공격 스킬이든 회복 스킬이든 부르는 방법이 똑같다.
//
// [구현 예시] 배율만 다른 공격 스킬이 많으니까 클래스 하나로 여러 스킬을 만들 수 있다.
//  class DamageSkill implements Skill {
//      DamageSkill(String name, int mpCost, double multiplier, TargetType targetType) { ... }
//      ...
//  }
//  new DamageSkill("강타", 6, 1.6, TargetType.ONE_ENEMY)
//  new DamageSkill("블리자드", 16, 1.4, TargetType.ALL_ENEMIES)
//  -> 회복은 HealSkill, 해제는 CleanseSkill 처럼 종류별로 하나씩 만들면 된다.
public interface Skill {

    // 스킬 이름. 버튼, 로그에 표시됨 (예: "파이어볼")
    String getName();

    // 쓰는 데 필요한 MP
    int getMpCost();

    // 누구한테 쓰는 스킬인지. 화면이 대상 고르는 방식을 정할 때 씀
    TargetType getTargetType();

    // 스킬 설명. 버튼에 마우스 올리면 보여줄 용도 (예: "적 1명에게 공격력 x2.2 데미지")
    String getDescription();

    // 스킬 효과를 실제로 적용한다.
    //
    // MP 소모는 여기서 하지 않는다. BattleEngine이 apply() 부르기 전에 user.useMp()로 처리한다.
    //
    // user: 스킬 쓰는 캐릭터
    // targets: 대상들 (화면이 TargetType에 맞게 채워서 보냄)
    // rng: 데미지 랜덤, 기절 확률 등에 쓸 랜덤 객체
    // 리턴: 일어난 일들 (DAMAGE, HEAL, STATUS 등)
    List<BattleEvent> apply(GameCharacter user, List<GameCharacter> targets, Random rng);
}
