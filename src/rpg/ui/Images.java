package rpg.ui;

import javax.swing.ImageIcon;

import rpg.character.Enemy;
import rpg.character.EnemyType;
import rpg.character.GameCharacter;
import rpg.character.Healer;
import rpg.character.Mage;
import rpg.character.Rogue;
import rpg.character.Warrior;

// 캐릭터 그림 불러오기. (양원근 담당)
//
// 그림 파일은 프로젝트 폴더 안의 images 폴더에 있다. (48 x 48 크기 png)
//  images/warrior.png, mage.png, healer.png, rogue.png
//  images/slime.png, goblin.png, skeleton.png, dark_mage.png, dragon.png
//
// "images/..." 경로는 프로그램을 실행한 폴더 기준이다.
// IntelliJ에서 실행하면 프로젝트 폴더에서 실행되니까 그대로 찾아진다.
// 파일을 못 찾으면 에러는 안 나고 그림만 안 나온다.
public class Images {

    // 캐릭터에 맞는 그림을 돌려준다
    public static ImageIcon of(GameCharacter c) {
        String file = "";

        // 아군은 직업(클래스)으로 구분
        if (c instanceof Warrior) {
            file = "warrior";
        } else if (c instanceof Mage) {
            file = "mage";
        } else if (c instanceof Healer) {
            file = "healer";
        } else if (c instanceof Rogue) {
            file = "rogue";
        } else if (c instanceof Enemy) {
            // 몬스터는 종류(EnemyType)로 구분
            Enemy enemy = (Enemy) c;
            EnemyType type = enemy.getType();
            if (type == EnemyType.SLIME) {
                file = "slime";
            } else if (type == EnemyType.GOBLIN) {
                file = "goblin";
            } else if (type == EnemyType.SKELETON) {
                file = "skeleton";
            } else if (type == EnemyType.DARK_MAGE) {
                file = "dark_mage";
            } else if (type == EnemyType.DRAGON) {
                file = "dragon";
            }
        }

        return new ImageIcon("images/" + file + ".png");
    }

    // 파일 이름으로 바로 불러오기 (타이틀 화면용). 예) Images.of("dragon")
    public static ImageIcon of(String file) {
        return new ImageIcon("images/" + file + ".png");
    }
}
