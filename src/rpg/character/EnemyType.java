package rpg.character;

// 몬스터 종류와 기본 수치. (명세서 3번 몬스터 표)
//
// 몬스터 수치는 여기 한 곳에만 둔다.
// 밸런스 조정할 때 이 숫자만 바꾸면 되고, 다른 코드는 안 고쳐도 된다.
//
// enum인데 생성자와 필드가 있는 형태다.
// SLIME("슬라임", 40, ...) 이렇게 쓰면 괄호 안 값이 아래 생성자로 들어간다.
// 사용 예) EnemyType.GOBLIN.getHp()  -> 55
//
// 몬스터를 enum으로 한 이유 (명세서 6번):
//  몬스터끼리는 수치와 행동 확률만 다르고 하는 일은 똑같아서,
//  클래스를 5개 만드는 대신 Enemy 클래스 하나 + 종류(enum)로 구분했다.
public enum EnemyType {
    //         이름          HP   공격  방어  속도  경험치
    SLIME     ("슬라임",       40,   8,    2,    5,    8),
    GOBLIN    ("고블린",       55,   12,   4,    12,   12),
    SKELETON  ("해골 병사",    70,   14,   8,    7,    15),
    DARK_MAGE ("다크 메이지",  50,   16,   3,    11,   18),
    DRAGON    ("드래곤",       600,  24,   12,   9,    0);  // 10층 보스. 잡으면 게임 끝이라 경험치 0

    private final String koreanName; // 화면에 나올 이름
    private final int hp;
    private final int attack;
    private final int defense;
    private final int speed;
    private final int exp;           // 잡았을 때 주는 경험치

    // enum 생성자는 자동으로 private. 위에 SLIME(...) 같은 걸 만들 때만 불린다.
    EnemyType(String koreanName, int hp, int attack, int defense, int speed, int exp) {
        this.koreanName = koreanName;
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.exp = exp;
    }

    public String getKoreanName() { return koreanName; }
    public int getHp() { return hp; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public int getSpeed() { return speed; }
    public int getExp() { return exp; }
}
