package rpg.ui;

import java.awt.CardLayout;
import java.util.List;
import java.util.Random;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;

import rpg.battle.BattleEngine;
import rpg.battle.BattleResult;
import rpg.run.Reward;
import rpg.run.Run;

// 게임 메인 창. (양원근 담당)
//
// 창은 이거 하나만 쓰고, 안에 들어가는 화면(JPanel)을 바꿔 끼우는 방식이다.
// 화면 바꾸는 건 CardLayout이 해준다. 카드 여러 장을 겹쳐두고 한 장만 보여주는 것과 같다.
//
// 화면 종류
//  TitlePanel      타이틀
//  FloorInfoPanel  층 정보 (전투 전)
//  BattlePanel     전투
//  RewardPanel     보상 선택
//  RestPanel       휴식 (3, 6, 9층 다음)
//  ResultPanel     결과 (클리어 / 게임 오버)
//
// 타이틀은 처음에 한 번만 만들고 "title"이라는 이름으로 계속 쓴다.
// 나머지 화면은 그때그때 내용이 달라서, 바꿀 때마다 새로 만들어서 "screen"이라는 이름으로 끼운다.
//
// 화면 흐름
//  타이틀 -> [새 게임] -> 층 정보 -> [전투 시작] -> 전투
//  전투 끝 -> 전멸이면 결과(게임 오버)
//          -> 10층에서 이겼으면 결과(클리어)
//          -> 아니면 보상 -> (3, 6, 9층이면 휴식) -> 다음 층 정보 -> ...
public class GameFrame extends JFrame {
    private CardLayout cards = new CardLayout(); // 화면 바꿔주는 레이아웃
    private JPanel root = new JPanel(cards);      // 모든 화면을 담는 패널
    private Run run;                              // 지금 진행 중인 게임. 새 게임 누르면 새로 만듦

    private JPanel screen;                        // 지금 끼워져 있는 화면 (타이틀 말고)
    private BgmPlayer bgmPlayer = new BgmPlayer();
    
    public GameFrame() {
        setTitle("턴제 로그라이크 RPG");
        setSize(1000, 700);                              // 창 크기 (가로, 세로)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // X 누르면 프로그램 종료
        setLocationRelativeTo(null);                     // 화면 가운데에 띄우기
        setResizable(false);                             // 위치를 숫자로 정해놔서 창 크기 못 바꾸게
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                bgmPlayer.stop();
            }
        });

        // 타이틀 화면은 처음에 한 번만 만들어 둔다
        root.add(new TitlePanel(this), "title");

        add(root);
        showTitle(); // 처음엔 타이틀 화면
    }

    // 새 화면으로 바꾸기. 예전 화면은 빼고 새 화면을 넣는다
    private void changeScreen(JPanel newScreen) {
        if (screen != null) {
            root.remove(screen);
        }
        screen = newScreen;
        root.add(screen, "screen");
        cards.show(root, "screen");
    }

    // 타이틀 화면 보여주기
    public void showTitle() {
        bgmPlayer.stop();
        cards.show(root, "title");
    }

    // 새 게임 시작. 타이틀의 [새 게임] 버튼을 누르면 불린다
    public void startNewGame() {
        run = new Run(new Random()); // 새 파티, 1층부터
        showFloorInfo();
    }

    // 현재 층 정보 화면
    public void showFloorInfo() {
        playFloorBgm();
        changeScreen(new FloorInfoPanel(this, run));
    }

    // 층 정보 화면의 [전투 시작] 버튼을 누르면 불린다
    public void startBattle() {
        BattleEngine engine = run.startFloor(); // 이번 층 몬스터 + 살아있는 파티로 전투 준비
        BattlePanel battlePanel = new BattlePanel(this, run, engine);
        changeScreen(battlePanel);
        battlePanel.begin(); // 화면을 띄운 다음에 전투 시작
    }

    // 전투 화면의 [다음으로] 버튼을 누르면 불린다
    public void afterBattle(BattleResult result) {
        run.finishBattle(result);

        if (run.isGameOver()) {
            bgmPlayer.stop();
            changeScreen(new ResultPanel(this, run, false)); // 전멸
        } else if (run.isCleared()) {
            bgmPlayer.stop();
            changeScreen(new ResultPanel(this, run, true));  // 10층 클리어
        } else {
            List<Reward> rewards = run.rollRewards();
            changeScreen(new RewardPanel(this, run, rewards, result.getExp()));
        }
    }

    // 보상을 고르면 불린다
    public void afterReward() {
        if (run.isRestFloor()) {
            changeScreen(new RestPanel(this, run)); // 3, 6, 9층이면 휴식
        } else {
            goNextFloor();
        }
    }

    // 다음 층으로
    public void goNextFloor() {
        run.nextFloor();
        showFloorInfo();
    }

    // 현재 층에 맞는 BGM 재생 (같은 곡이면 끊기지 않고 계속 재생)
    private void playFloorBgm() {
        int floor = run.getCurrentFloor();
        if (floor == 10) {
            bgmPlayer.play("boss.wav");
        } else if (floor >= 4) {
            bgmPlayer.play("battle2.wav");
        } else {
            bgmPlayer.play("battle1.wav");
        }
    }

}
