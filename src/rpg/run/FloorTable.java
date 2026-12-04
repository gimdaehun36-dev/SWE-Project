package rpg.run;

import java.util.ArrayList;
import java.util.List;

import rpg.character.EnemyType;

// 층마다 나오는 몬스터 정보. (양원근 담당, 명세서 3번 층 표)
//
//  1층 슬라임 x2            6층 다크 메이지, 해골 병사 (휴식)
//  2층 슬라임, 고블린        7층 다크 메이지, 고블린 x2
//  3층 고블린 x2 (휴식)      8층 해골 병사 x2, 다크 메이지
//  4층 해골 병사, 슬라임 x2  9층 다크 메이지 x2, 해골 병사 (휴식)
//  5층 해골 병사, 고블린 x2  10층 드래곤
//
// 층 구성을 바꾸고 싶으면 이 파일만 고치면 된다.
// 객체를 만들 필요 없이 FloorTable.enemiesOf(3) 처럼 static으로 쓴다.
public class FloorTable {

    // 마지막 층. 이 층 몬스터를 다 잡으면 클리어
    public static final int LAST_FLOOR = 10;

    // 그 층에 나오는 몬스터 종류 리스트.
    //
    // 예) enemiesOf(2) -> [SLIME, GOBLIN]
    //
    // 몬스터 "종류"만 돌려준다. 실제 Enemy 객체를 만드는 건 Run.startFloor()에서 한다.
    //
    // floor: 층 번호 (1~10)
    // 리턴: 몬스터 종류 리스트
    public static List<EnemyType> enemiesOf(int floor) {
        List<EnemyType> list = new ArrayList<>();

        if (floor == 1) {
            list.add(EnemyType.SLIME);
            list.add(EnemyType.SLIME);
        } else if (floor == 2) {
            list.add(EnemyType.SLIME);
            list.add(EnemyType.GOBLIN);
        } else if (floor == 3) {
            list.add(EnemyType.GOBLIN);
            list.add(EnemyType.GOBLIN);
        } else if (floor == 4) {
            list.add(EnemyType.SKELETON);
            list.add(EnemyType.SLIME);
            list.add(EnemyType.SLIME);
        } else if (floor == 5) {
            list.add(EnemyType.SKELETON);
            list.add(EnemyType.GOBLIN);
            list.add(EnemyType.GOBLIN);
        } else if (floor == 6) {
            list.add(EnemyType.DARK_MAGE);
            list.add(EnemyType.SKELETON);
        } else if (floor == 7) {
            list.add(EnemyType.DARK_MAGE);
            list.add(EnemyType.GOBLIN);
            list.add(EnemyType.GOBLIN);
        } else if (floor == 8) {
            list.add(EnemyType.SKELETON);
            list.add(EnemyType.SKELETON);
            list.add(EnemyType.DARK_MAGE);
        } else if (floor == 9) {
            list.add(EnemyType.DARK_MAGE);
            list.add(EnemyType.DARK_MAGE);
            list.add(EnemyType.SKELETON);
        } else if (floor == 10) {
            list.add(EnemyType.DRAGON);
        } else {
            // 1~10층 말고 다른 숫자가 들어오면 잘못 부른 거니까 에러
            throw new IllegalArgumentException("없는 층: " + floor);
        }

        return list;
    }

    // 이 층을 클리어하고 나서 휴식하는 층인지.
    // 3, 6, 9층을 클리어하면 보상 고른 다음에 휴식 화면으로 간다.
    public static boolean isRestFloor(int floor) {
        return floor == 3 || floor == 6 || floor == 9;
    }
}
