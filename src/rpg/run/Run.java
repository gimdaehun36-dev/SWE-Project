package rpg.run;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import rpg.battle.BattleEngine;
import rpg.battle.BattleResult;
import rpg.character.PlayerCharacter;

// 게임 한 판의 상태. (양원근 담당)
//
// 새 게임을 시작할 때 하나 만들고, 클리어하거나 전멸할 때까지 계속 쓴다.
// 파티(캐릭터 4명)와 지금 몇 층인지를 들고 있다.
//
// [층이 바뀌어도 HP, 독, 죽은 게 유지되는 이유] (명세서 6번)
//  전투가 끝나도 캐릭터 객체를 버리지 않고 이 클래스가 계속 들고 있다.
//  다음 층에서 "같은 객체"로 새 전투를 시작하니까 HP와 독이 그대로 남아 있다.
//  따로 저장하고 불러오는 코드가 필요 없다.
//  죽은 캐릭터는 getAliveMembers()에서 걸러져서 다음 전투에 안 들어간다.
//
// [화면에서 쓰는 순서]
//  1. run = new Run(new Random())
//  2. engine = run.startFloor()            -> 전투 화면으로
//  3. 전투 끝나면 run.finishBattle(engine.getResult())
//  4. run.isGameOver()면 결과 화면, 아니면
//  5. 10층이었으면(run.isCleared()) 결과 화면, 아니면
//  6. rewards = run.rollRewards()          -> 보상 화면, 고르면 run.chooseReward(r)
//  7. run.isRestFloor()면 run.rest()       -> 휴식 화면
//  8. run.nextFloor() 하고 2번으로
public class Run {
    private List<PlayerCharacter> party = new ArrayList<>(); // 파티 4명 (죽은 사람도 계속 들고 있음)
    private int currentFloor = 1;                             // 지금 층 (1~10)
    private Random rng;                                       // 랜덤. 전투, 보상 뽑기에 씀

    // 새 게임을 시작한다. 레벨 1 파티 4명, 1층부터.
    //
    // rng: 랜덤 객체. 게임할 때는 new Random(), 테스트할 때는 new Random(42)처럼 숫자 넣기
    public Run(Random rng) {
        this.rng = rng;
        // TODO(양원근) 전사, 마법사, 힐러, 도적 만들어서 party에 넣기
        // party.add(new Warrior("전사"));
        // party.add(new Mage("마법사"));
        // ...
    }

    // 현재 층 전투를 준비한다.
    //
    // 리턴: 전투 화면에 넘길 BattleEngine
    public BattleEngine startFloor() {
        // TODO(양원근)
        // 1. FloorTable.enemiesOf(currentFloor)로 몬스터 종류 리스트 받기
        // 2. 종류마다 new Enemy(종류, 이름) 만들어서 리스트에 담기
        //    같은 종류가 2마리 이상이면 이름 뒤에 " A", " B" 붙이기 (화면에서 구분하려고)
        // 3. return new BattleEngine(getAliveMembers(), 몬스터리스트, rng);
        //    -> 살아있는 사람만 넘기는 게 중요 (영구 사망)
        throw new UnsupportedOperationException("아직 구현 안 됨");
    }

    // 전투가 끝나고 결과를 받는다.
    // 경험치, 레벨업은 이미 BattleEngine이 처리했으니 여기서 할 일은 많지 않다.
    // (결과 화면에 보여줄 기록을 남기고 싶으면 여기서: 잡은 몬스터 수, 마지막 전투 결과 등)
    public void finishBattle(BattleResult result) {
        // TODO(양원근)
        throw new UnsupportedOperationException("아직 구현 안 됨");
    }

    // 보상 후보 3개를 랜덤으로 뽑는다. 3개는 서로 달라야 한다.
    //
    // 힌트: 보상 6개를 전부 리스트에 넣고 Collections.shuffle(리스트, rng) 한 다음 앞에서 3개
    public List<Reward> rollRewards() {
        // TODO(양원근)
        throw new UnsupportedOperationException("아직 구현 안 됨");
    }

    // 플레이어가 고른 보상을 살아있는 사람한테 적용
    public void chooseReward(Reward reward) {
        reward.apply(getAliveMembers());
    }

    // 지금 층이 클리어 후 휴식하는 층(3, 6, 9층)인지
    public boolean isRestFloor() {
        return FloorTable.isRestFloor(currentFloor);
    }

    // 휴식. 살아있는 사람만 HP를 최대 HP의 40%, MP를 최대 MP의 50%만큼 회복한다.
    // 죽은 사람은 안 살아나고, 독도 안 풀린다.
    public void rest() {
        // TODO(양원근)
        // for (PlayerCharacter p : getAliveMembers()) {
        //     p.heal(p.getMaxHp() * 40 / 100);
        //     p.restoreMp(p.getMaxMp() * 50 / 100);
        // }
        throw new UnsupportedOperationException("아직 구현 안 됨");
    }

    // 다음 층으로
    public void nextFloor() {
        currentFloor++;
    }

    // 10층 보스까지 잡았으면 true.
    // 힌트: 마지막 층이고, 살아있는 사람이 있고, 마지막 전투를 이겼으면 클리어
    //       (finishBattle에서 마지막 결과를 필드에 저장해 두면 편함)
    public boolean isCleared() {
        // TODO(양원근)
        throw new UnsupportedOperationException("아직 구현 안 됨");
    }

    // 살아있는 사람이 한 명도 없으면 게임 오버
    public boolean isGameOver() {
        return getAliveMembers().isEmpty();
    }

    // 살아있는 사람만 골라서 새 리스트로 돌려준다 (전투, 보상, 휴식에 씀)
    public List<PlayerCharacter> getAliveMembers() {
        List<PlayerCharacter> alive = new ArrayList<>();
        for (PlayerCharacter p : party) {
            if (!p.isDead()) {
                alive.add(p);
            }
        }
        return alive;
    }

    // 죽은 사람 포함 4명 전부. 화면에서 죽은 사람도 회색으로 보여줄 때 씀
    public List<PlayerCharacter> getParty() {
        return party;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }
}
