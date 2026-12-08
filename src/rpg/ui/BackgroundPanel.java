package rpg.ui;

import java.awt.Graphics;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

// 던전 돌벽 배경이 깔린 패널. (양원근 담당)
//
// 모든 화면(타이틀, 층 정보, 전투, 보상, 휴식, 결과)이 JPanel 대신 이걸 상속받는다.
// 그래서 화면마다 배경을 따로 그릴 필요가 없다.
//
// 레이아웃은 null (setBounds로 위치를 직접 정하는 방식)로 미리 맞춰 둔다.
public class BackgroundPanel extends JPanel {
    private Image background = new ImageIcon("images/background.png").getImage();

    public BackgroundPanel() {
        setLayout(null);
        setBackground(Style.BACK); // 배경 그림을 못 찾으면 이 색으로 칠해짐
    }

    // Swing이 이 패널을 그릴 때 자동으로 부르는 메소드.
    // 원래 그리던 것(super) 위에 배경 그림을 창 크기에 맞춰 그린다.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
    }
}
