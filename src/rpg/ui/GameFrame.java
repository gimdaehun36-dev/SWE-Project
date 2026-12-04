package rpg.ui;

import java.awt.CardLayout;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import rpg.run.Run;

// 게임 메인 창. (양원근 담당)
//
// 창은 이거 하나만 쓰고, 안에 들어가는 화면(JPanel)을 바꿔 끼우는 방식이다.
// 화면 바꾸는 건 CardLayout이 해준다. 카드 여러 장을 겹쳐두고 한 장만 보여주는 것과 같다.
//
// root 패널 안에 들어갈 화면들 (이름은 cards.show 할 때 씀)
//  "title"   타이틀 화면 (TitlePanel)          -> 완성
//  "floor"   층 정보 화면 (FloorInfoPanel)     -> 완성
//  "battle"  전투 화면 (BattlePanel)          -> 아직
//  "reward"  보상 선택                         -> 아직
//  "rest"    휴식                              -> 아직
//  "result"  결과 (클리어 / 게임 오버)          -> 아직
//
// 화면 흐름은 Run 클래스 주석의 "화면에서 쓰는 순서" 참고.
public class GameFrame extends JFrame {
    private CardLayout cards = new CardLayout(); // 화면 바꿔주는 레이아웃
    private JPanel root = new JPanel(cards);      // 모든 화면을 담는 패널
    private Run run;                              // 지금 진행 중인 게임. 새 게임 누르면 새로 만듦

    private FloorInfoPanel floorPanel;            // 층 정보 화면 (층마다 새로 만들어서 따로 들고 있음)

    public GameFrame() {
        setTitle("턴제 로그라이크 RPG");
        setSize(1000, 700);                              // 창 크기 (가로, 세로)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // X 누르면 프로그램 종료
        setLocationRelativeTo(null);                     // 화면 가운데에 띄우기

        // 타이틀 화면은 처음에 한 번만 만들어 둔다
        root.add(new TitlePanel(this), "title");

        add(root);
        showTitle(); // 처음엔 타이틀 화면
    }

    // 타이틀 화면 보여주기
    public void showTitle() {
        cards.show(root, "title");
    }

    // 새 게임 시작. 타이틀의 [새 게임] 버튼을 누르면 불린다
    public void startNewGame() {
        run = new Run(new Random()); // 새 파티, 1층부터
        showFloorInfo();
    }

    // 현재 층 정보 화면 보여주기
    public void showFloorInfo() {
        // 예전 층 화면이 있으면 빼고, 지금 층 정보로 새로 만든다
        if (floorPanel != null) {
            root.remove(floorPanel);
        }
        floorPanel = new FloorInfoPanel(this, run);
        root.add(floorPanel, "floor");
        cards.show(root, "floor");
    }

    // 층 정보 화면의 [전투 시작] 버튼을 누르면 불린다
    public void startBattle() {
        // TODO(양원근) 전투 화면 만들기
        //  BattleEngine engine = run.startFloor();
        //  BattlePanel 만들어서 root에 add 하고 cards.show(root, "battle");
        //  (김대훈 전투 코드가 완성돼야 실제로 돌아감)
        JOptionPane.showMessageDialog(this, "전투 화면은 아직 만드는 중입니다.");
    }
}
