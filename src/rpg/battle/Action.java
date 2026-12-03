package rpg.battle;

import rpg.character.GameCharacter;
import rpg.character.Skill;

// "누가, 무엇을, 누구한테" 하는지를 담은 객체.
//
// [누가 만드나]
//  - 아군 행동: 화면(양원근, BattlePanel)이 플레이어가 누른 버튼을 보고 만들어서
//    BattleEngine.submit(action)으로 넘긴다.
//  - 적 행동: 전투(김대훈)의 EnemyBehavior.decide()가 만든다.
//
// [만드는 법]
//  new Action(ActionType.ATTACK, 전사, null, 고블린)      일반 공격
//  new Action(ActionType.SKILL, 마법사, 파이어볼, 고블린)  적 1명한테 스킬
//  new Action(ActionType.SKILL, 마법사, 블리자드, null)    적 전체 스킬은 대상 null
//  new Action(ActionType.SKILL, 힐러, 힐, 전사)           아군한테 스킬
//  new Action(ActionType.DEFEND, 전사, null, null)        방어는 스킬, 대상 둘 다 null
//
// 적 전체 스킬은 대상을 안 넣고 null로 보내면 BattleEngine이 살아있는 적 전부한테 쓴다.
public class Action {
    private ActionType type;       // 공격 / 스킬 / 방어
    private GameCharacter actor;   // 행동하는 캐릭터
    private Skill skill;           // 스킬일 때만 값이 있고, 아니면 null
    private GameCharacter target;  // 대상 1명. 방어나 전체 스킬이면 null

    // type   : 공격, 스킬, 방어 중 하나
    // actor  : 행동하는 캐릭터
    // skill  : 쓸 스킬 (스킬 아니면 null)
    // target : 대상 (방어, 전체 스킬이면 null)
    public Action(ActionType type, GameCharacter actor, Skill skill, GameCharacter target) {
        this.type = type;
        this.actor = actor;
        this.skill = skill;
        this.target = target;
    }

    public ActionType getType() {
        return type;
    }

    public GameCharacter getActor() {
        return actor;
    }

    // 스킬이 아니면 null이니까 쓰기 전에 getType() == ActionType.SKILL 인지 확인할 것
    public Skill getSkill() {
        return skill;
    }

    // 방어나 전체 스킬이면 null
    public GameCharacter getTarget() {
        return target;
    }
}
