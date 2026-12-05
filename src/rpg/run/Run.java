package rpg.run;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import rpg.battle.BattleEngine;
import rpg.battle.BattleResult;
import rpg.character.Enemy;
import rpg.character.EnemyType;
import rpg.character.Healer;
import rpg.character.Mage;
import rpg.character.PlayerCharacter;
import rpg.character.Rogue;
import rpg.character.Warrior;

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
    private BattleResult lastResult = null;                   // 마지막 전투 결과 (아직 전투 안 했으면 null)

    // 새 게임을 시작한다. 레벨 1 파티 4명, 1층부터.
    //
    // rng: 랜덤 객체. 게임할 때는 new Random(), 테스트할 때는 new Random(42)처럼 숫자 넣기
    public Run(Random rng) {
        this.rng = rng;
        // 파티 4명 만들기. 순서대로 화면에 나온다
        party.add(new Warrior("전사"));
        party.add(new Mage("마법사"));
        party.add(new Healer("힐러"));
        party.add(new Rogue("도적"));
    }

    // 현재 층 전투를 준비한다.
    //
    // 리턴: 전투 화면에 넘길 BattleEngine
    public BattleEngine startFloor() {
        List<Enemy> enemies = makeEnemies();

        // 살아있는 사람만 넘기는 게 중요 (죽은 사람은 다음 전투에 못 나감)
        return new BattleEngine(getAliveMembers(), enemies, rng);
    }

    // 현재 층에 나올 몬스터 객체들을 만든다.
    // 층 정보 화면에서 "이번 층 몬스터"를 보여줄 때도 쓴다.
    //
    // 같은 종류가 2마리 이상이면 이름 뒤에 A, B, C를 붙인다.
    //  예) 1층: 슬라임 A, 슬라임 B
    //      2층: 슬라임, 고블린 (한 마리씩이라 안 붙임)
    public List<Enemy> makeEnemies() {
        List<EnemyType> types = FloorTable.enemiesOf(currentFloor);
        List<Enemy> enemies = new ArrayList<>();

        for (int i = 0; i < types.size(); i++) {
            EnemyType type = types.get(i);

            // 이 종류가 이번 층에 몇 마리 나오는지 센다
            int total = 0;
            for (int k = 0; k < types.size(); k++) {
                if (types.get(k) == type) {
                    total++;
                }
            }

            // 이 몬스터가 같은 종류 중에서 몇 번째인지 센다 (0번째, 1번째 ...)
            int order = 0;
            for (int k = 0; k < i; k++) {
                if (types.get(k) == type) {
                    order++;
                }
            }

            String name = type.getKoreanName();
            if (total >= 2) {
                // 0번째면 A, 1번째면 B, 2번째면 C
                if (order == 0) {
                    name = name + " A";
                } else if (order == 1) {
                    name = name + " B";
                } else {
                    name = name + " C";
                }
            }

            enemies.add(new Enemy(type, name));
        }

        return enemies;
    }

    // 전투가 끝나고 결과를 받는다.
    // 경험치, 레벨업은 이미 BattleEngine이 처리했으니 여기서 할 일은 많지 않다.
    // (결과 화면에 보여줄 기록을 남기고 싶으면 여기서: 잡은 몬스터 수, 마지막 전투 결과 등)
    public void finishBattle(BattleResult result) {
        // 지금은 결과를 저장만 해둔다. isCleared()에서 이겼는지 확인할 때 씀
        lastResult = result;
    }

    // 보상 후보 3개를 랜덤으로 뽑는다. 3개는 서로 달라야 한다.
    //
    // 힌트: 보상 6개를 전부 리스트에 넣고 Collections.shuffle(리스트, rng) 한 다음 앞에서 3개
    public List<Reward> rollRewards() {
        // 보상 6개를 전부 리스트에 넣는다
        List<Reward> all = new ArrayList<>();
        all.add(new FirstAidReward());
        all.add(new ManaSpringReward());
        all.add(new WhetstoneReward());
        all.add(new ShieldReward());
        all.add(new LifeFruitReward());
        all.add(new AntidoteReward());

        // 순서를 랜덤으로 섞는다 (rng를 넣어야 seed 고정했을 때 같은 결과가 나옴)
        Collections.shuffle(all, rng);

        // 앞에서 3개만 고른다. 섞은 다음 앞에서 뽑으니까 겹치는 일이 없다
        List<Reward> three = new ArrayList<>();
        three.add(all.get(0));
        three.add(all.get(1));
        three.add(all.get(2));
        return three;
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
        List<PlayerCharacter> alive = getAliveMembers();
        for (int i = 0; i < alive.size(); i++) {
            PlayerCharacter p = alive.get(i);
            p.heal(p.getMaxHp() * 40 / 100);
            p.restoreMp(p.getMaxMp() * 50 / 100);
        }
    }

    // 다음 층으로
    public void nextFloor() {
        currentFloor++;
    }

    // 10층 보스까지 잡았으면 true.
    // 힌트: 마지막 층이고, 살아있는 사람이 있고, 마지막 전투를 이겼으면 클리어
    //       (finishBattle에서 마지막 결과를 필드에 저장해 두면 편함)
    public boolean isCleared() {
        // 아직 전투를 한 번도 안 했으면 클리어일 수 없음
        if (lastResult == null) {
            return false;
        }
        // 마지막 층이 아니면 클리어 아님
        if (currentFloor != FloorTable.LAST_FLOOR) {
            return false;
        }
        // 마지막 층에서 이겼으면 클리어
        return lastResult.isVictory();
    }

    // 살아있는 사람이 한 명도 없으면 게임 오버
    // 마지막 전투 결과 (아직 전투 안 했으면 null)
    public BattleResult getLastResult() {
        return lastResult;
    }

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
