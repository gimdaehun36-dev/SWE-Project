package rpg.battle;

import java.util.List;
import java.util.Random;

import rpg.character.Enemy;
import rpg.character.PlayerCharacter;

// 몬스터가 자기 차례에 뭘 할지 정하는 규칙. (김대훈 담당)
//
// [왜 인터페이스로 뺐나]
//  몬스터마다 행동 방식이 다르다 (명세서 3번 몬스터 표).
//  Enemy 클래스 안에 "슬라임이면 이거, 고블린이면 저거" 하고 if문을 쓰면
//  몬스터가 늘어날 때마다 Enemy가 계속 길어진다.
//  그래서 행동 규칙만 따로 빼서, 몬스터마다 다른 구현을 끼워 넣을 수 있게 했다.
//  (수업 때 DieselEngineMountable 예제랑 같은 방식)
//
// [구현 예시]
//  class SlimeBehavior implements EnemyBehavior {
//      public Action decide(...) {
//          // 살아있는 아군 중 아무나 골라서 공격
//          PlayerCharacter target = players.get(rng.nextInt(players.size()));
//          return new Action(ActionType.ATTACK, self, null, target);
//      }
//  }
//
//  확률로 행동 고르기 (고블린: 공격 70%, 독 찌르기 30%)
//      int r = rng.nextInt(100); // 0~99
//      if (r < 70) { 공격 } else { 독 찌르기 }
public interface EnemyBehavior {

    // 이번 차례에 할 행동을 정해서 돌려준다.
    //
    // self: 행동하는 몬스터 자신
    // players: 살아있는 아군 리스트 (공격 대상 후보)
    // allies: 살아있는 같은 편 몬스터 리스트 (자기 자신 포함)
    // rng: 랜덤 숫자 뽑을 때 이걸 써야 함 (new Random() 따로 만들지 말 것)
    // 리턴: 할 행동
    Action decide(Enemy self, List<PlayerCharacter> players, List<Enemy> allies, Random rng);
}
