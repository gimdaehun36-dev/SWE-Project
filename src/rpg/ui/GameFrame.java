package rpg.ui;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import rpg.run.Run;

// 게임 메인 창. (양원근 담당)
//
// 창은 이거 하나만 쓰고, 안에 들어가는 화면(JPanel)을 바꿔 끼우는 방식이다.
// 화면 바꾸는 건 CardLayout이 해준다. 카드 여러 장을 겹쳐두고 한 장만 보여주는 것과 같다.
//
//  root 패널 안에 들어갈 화면들 (이름은 cards.show 할 때 씀)
//   "title"   타이틀 화면 (새 게임, 종료 버튼)
//   "battle"  전투 화면 (BattlePanel)
//   "reward"  보상 선택
//   "rest"    휴식
//   "result"  결과 (클리어 / 게임 오버)
//
//  화면 바꾸기: cards.show(root, "battle");
//
// 화면 흐름은 명세서 4번 유스케이스, Run 클래스 주석의 "화면에서 쓰는 순서" 참고.
public class GameFrame extends JFrame {
    private CardLayout cards = new CardLayout();  // 화면 바꿔주는 레이아웃
    private JPanel root = new JPanel(cards);       // 모든 화면을 담는 패널
    private Run run;                               // 지금 진행 중인 게임. 새 게임 누르면 new Run(...)

    public GameFrame() {
        setTitle("턴제 로그라이크 RPG");
        setSize(1000, 700);                              // 창 크기 (가로, 세로)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // X 누르면 프로그램 종료
        setLocationRelativeTo(null);                     // 화면 가운데에 띄우기

        // TODO(양원근) 타이틀, 전투, 보상, 휴식, 결과 화면 만들어서 root에 add
        // 예) root.add(new TitlePanel(this), "title");
        //     새 게임 버튼 -> run = new Run(new Random()); 전투 화면으로
        // 지금은 임시로 글자 하나만 띄워 둠
        root.add(new JLabel("턴제 로그라이크 RPG (만드는 중)", SwingConstants.CENTER), "title");

        add(root);
        cards.show(root, "title"); // 처음엔 타이틀 화면
    }
}
