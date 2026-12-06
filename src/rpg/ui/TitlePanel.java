package rpg.ui;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// 타이틀 화면. (양원근 담당)
//
// 게임 제목, [새 게임] 버튼, [종료] 버튼이 있다.
// 위치는 setBounds(x, y, 가로, 세로)로 직접 정했다. (창 크기 1000 x 700 기준)
public class TitlePanel extends JPanel implements ActionListener {
    private GameFrame frame;        // 버튼 누르면 화면을 바꿔야 해서 창을 들고 있음
    private JButton newGameButton;  // 새 게임
    private JButton exitButton;     // 종료

    public TitlePanel(GameFrame frame) {
        this.frame = frame;

        // 레이아웃을 안 쓰고 위치를 직접 정한다
        setLayout(null);

        // 제목
        JLabel title = new JLabel("턴제 로그라이크 RPG", SwingConstants.CENTER);
        title.setFont(new Font("맑은 고딕", Font.BOLD, 40));
        title.setBounds(0, 180, 1000, 60);
        add(title);

        // 부제목
        JLabel subTitle = new JLabel("4명의 파티로 지하 10층까지 내려가세요", SwingConstants.CENTER);
        subTitle.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        subTitle.setBounds(0, 250, 1000, 30);
        add(subTitle);

        // 그림: 우리 파티 4명 vs 드래곤
        String[] pictureFiles = {"warrior", "mage", "healer", "rogue", "dragon"};
        int x = 335;
        for (int i = 0; i < pictureFiles.length; i++) {
            if (i == 4) {
                // 드래곤 앞에 "VS" 글자
                JLabel vs = new JLabel("VS", SwingConstants.CENTER);
                vs.setFont(new Font("맑은 고딕", Font.BOLD, 20));
                vs.setBounds(x, 295, 48, 48);
                add(vs);
                x = x + 60;
            }
            JLabel picture = new JLabel(Images.of(pictureFiles[i]));
            picture.setBounds(x, 295, 48, 48);
            add(picture);
            x = x + 60;
        }

        // 새 게임 버튼
        newGameButton = new JButton("새 게임");
        newGameButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        newGameButton.setBounds(400, 380, 200, 50);
        newGameButton.addActionListener(this); // 누르면 아래 actionPerformed가 불림
        add(newGameButton);

        // 종료 버튼
        exitButton = new JButton("종료");
        exitButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        exitButton.setBounds(400, 450, 200, 50);
        exitButton.addActionListener(this);
        add(exitButton);
    }

    // 버튼을 누르면 불린다. 어떤 버튼인지는 e.getSource()로 확인
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == newGameButton) {
            frame.startNewGame();
        } else if (e.getSource() == exitButton) {
            System.exit(0); // 프로그램 종료
        }
    }
}
