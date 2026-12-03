package rpg.ui;

import javax.swing.JPanel;

import rpg.battle.BattleEngine;

// 전투 화면. (양원근 담당)
//
// [화면 구성 예시]
//  위쪽: 적 이름 + HP바   예) 슬라임 A  30/40
//  가운데: 아군 이름 + HP바 + MP + 상태이상   예) 전사 98/120 MP 14 독(2)
//  아래: 전투 로그 (JTextArea + JScrollPane)
//  맨 아래: [공격] [스킬] [방어] 버튼
//  HP바는 JProgressBar 쓰면 쉬움
//
// [하는 일 순서]
//  1. 처음에 engine.start()를 부르고 돌려받은 이벤트를 로그에 찍기
//  2. engine.isOver()가 false면 engine.getCurrentActor()로 누구 차례인지 표시하고 버튼 켜기
//  3. 버튼 누르면
//     - 공격: 적 고르기 -> new Action(ActionType.ATTACK, actor, null, 고른적)
//     - 스킬: engine.getUsableSkills()로 스킬 목록 보여주기 (MP 모자란 건 안 나옴)
//             스킬의 getTargetType()에 따라
//               ONE_ENEMY   -> 적 고르기
//               ALL_ENEMIES -> 고르기 없이 대상 null
//               ONE_ALLY    -> 살아있는 아군 고르기
//             -> new Action(ActionType.SKILL, actor, 고른스킬, 고른대상)
//     - 방어: new Action(ActionType.DEFEND, actor, null, null)
//  4. engine.submit(action) 부르고 돌려받은 이벤트를 로그에 찍기
//     이벤트를 한 번에 다 찍으면 너무 빨라서, javax.swing.Timer로 0.3~0.5초마다 하나씩 찍으면 보기 좋음
//     찍는 동안에는 버튼을 꺼두기 (setEnabled(false)) -> 두 번 누르는 거 방지
//  5. 이벤트를 찍을 때마다 HP바 다시 그리기 (캐릭터 객체의 getHp()를 다시 읽으면 됨)
//  6. engine.isOver()가 true면 engine.getResult()를 받아서 run.finishBattle()에 넘기고 다음 화면으로
//
// [주의]
//  - 여기서 캐릭터 HP를 직접 바꾸면 안 됨. 바꾸는 건 전부 engine이 한다. 화면은 보여주기만.
//  - 전투 코드(김대훈)가 다 안 만들어졌을 때는, 가짜 BattleEvent 리스트를 직접 만들어서
//    화면이 잘 나오는지 먼저 테스트해 볼 수 있다.
//    예) new BattleEvent(EventType.DAMAGE, "고블린", 20, "고블린에게 20 데미지")
public class BattlePanel extends JPanel {
    private BattleEngine engine; // 이번 전투를 진행하는 엔진

    // engine: Run.startFloor()가 만들어 준 엔진
    public BattlePanel(BattleEngine engine) {
        this.engine = engine;
        // TODO(양원근) 위의 화면 구성대로 컴포넌트 만들기
    }
}
