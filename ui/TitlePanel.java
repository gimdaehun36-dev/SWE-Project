package rpg.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

// 타이틀 화면. (양원근 담당)
//
// 게임 제목, 파티 4명 VS 드래곤 그림, [새 게임] [종료] 버튼이 있다.
// 위치는 setBounds(x, y, 가로, 세로)로 직접 정했다. (창 크기 1000 x 700 기준)
public class TitlePanel extends BackgroundPanel implements ActionListener {
    private GameFrame frame;        // 버튼 누르면 화면을 바꿔야 해서 창을 들고 있음
    private JButton newGameButton;  // 새 게임
    private JButton exitButton;     // 종료

    public TitlePanel(GameFrame frame) {
        this.frame = frame;

        // 제목 (금색, 크게)
        JLabel title = Style.boldLabel("턴제 로그라이크 RPG", 58, Style.GOLD);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBounds(0, 105, 1000, 80);
        add(title);

        // 부제목
        JLabel subTitle = Style.label("4명의 파티로 지하 10층까지 내려가세요", 24, Style.SUB_TEXT);
        subTitle.setHorizontalAlignment(SwingConstants.CENTER);
        subTitle.setBounds(0, 190, 1000, 36);
        add(subTitle);

        // 그림: 우리 파티 4명 VS 드래곤 (96 x 96으로 크게)
        String[] pictureFiles = {"warrior", "mage", "healer", "rogue", "dragon"};
        int x = 170;
        for (int i = 0; i < pictureFiles.length; i++) {
            if (i == 4) {
                // 드래곤 앞에 "VS" 글자
                JLabel vs = Style.boldLabel("VS", 34, Style.RED);
                vs.setHorizontalAlignment(SwingConstants.CENTER);
                vs.setBounds(x, 255, 96, 96);
                add(vs);
                x = x + 110;
            }
            JLabel picture = new JLabel(Images.of(pictureFiles[i], 96));
            picture.setBounds(x, 255, 96, 96);
            add(picture);
            x = x + 110;
        }

        // 새 게임 버튼
        newGameButton = Style.button("새 게임", 28);
        newGameButton.setBounds(370, 405, 260, 66);
        newGameButton.addActionListener(this); // 누르면 아래 actionPerformed가 불림
        add(newGameButton);

        // 종료 버튼
        exitButton = Style.button("종료", 28);
        exitButton.setBounds(370, 490, 260, 66);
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
