package rpg.run;

import java.util.List;

import rpg.character.PlayerCharacter;

// 전투에서 이기고 고르는 보상. (양원근 담당)
//
// 보상 종류마다 이 인터페이스를 구현한 클래스를 만든다. (명세서 3번 보상 목록)
//   응급 처치   HP를 최대 HP의 25%만큼 회복
//   마나 샘     MP 전부 회복
//   숫돌        공격력 +2
//   방패 보강   방어력 +2
//   생명의 열매 최대 HP +10
//   해독제      독 제거
//
// [구현 예시]
//  class WhetstoneReward implements Reward {
//      public String getName() { return "숫돌"; }
//      public String getDescription() { return "살아있는 아군 공격력 +2"; }
//      public void apply(List<PlayerCharacter> aliveMembers) {
//          for (PlayerCharacter p : aliveMembers) {
//              p.increaseStats(0, 2, 0);
//          }
//      }
//  }
//
// 보상 화면(RewardPanel)은 getName(), getDescription()으로 버튼을 만들고,
// 플레이어가 고르면 Run.chooseReward(reward)를 부른다.
public interface Reward {

    // 보상 이름. 버튼에 표시 (예: "숫돌")
    String getName();

    // 보상 설명 (예: "살아있는 아군 공격력 +2")
    String getDescription();

    // 보상 효과를 적용한다.
    //
    // aliveMembers: 살아있는 아군만 들어온다 (죽은 사람은 보상 못 받음)
    void apply(List<PlayerCharacter> aliveMembers);
}
