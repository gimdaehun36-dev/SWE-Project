package rpg.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import rpg.character.PlayerCharacter;
import rpg.run.Run;

// 결과 화면. (양원근 담당)
//
// 10층 보스를 잡았거나(클리어) 파티가 전멸했을 때(게임 오버) 나온다.
// 도달한 층과 파티 최종 상태를 보여주고 타이틀로 돌아간다.
public class ResultPanel extends JPanel implements ActionListener {
    private GameFrame frame;
    private JButton titleButton;

    // cleared: 클리어면 true, 게임 오버면 false
    public ResultPanel(GameFrame frame, Run run, boolean cleared) {
        this.frame = frame;

        setLayout(null);

        JLabel title;
        if (cleared) {
            title = new JLabel("클리어!", SwingConstants.CENTER);
            title.setForeground(new Color(0, 120, 0));
        } else {
            title = new JLabel("게임 오버", SwingConstants.CENTER);
            title.setForeground(new Color(170, 0, 0));
        }
        title.setFont(new Font("맑은 고딕", Font.BOLD, 48));
        title.setBounds(0, 60, 1000, 70);
        add(title);

        String floorText;
        if (cleared) {
            floorText = "지하 10층의 드래곤을 쓰러뜨렸습니다!";
        } else {
            floorText = "지하 " + run.getCurrentFloor() + "층에서 파티가 전멸했습니다.";
        }
        JLabel floorLabel = new JLabel(floorText, SwingConstants.CENTER);
        floorLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
        floorLabel.setBounds(0, 140, 1000, 35);
        add(floorLabel);

        // ---------- 파티 최종 상태 ----------
        List<PlayerCharacter> party = run.getParty();
        int y = 220;
        for (int i = 0; i < party.size(); i++) {
            PlayerCharacter p = party.get(i);
            String state;
            if (p.isDead()) {
                state = "사망";
            } else {
                state = "생존 (HP " + p.getHp() + "/" + p.getMaxHp() + ")";
            }
            JLabel label = new JLabel(p.getName() + "   Lv." + p.getLevel() + "   " + state,
                    SwingConstants.CENTER);
            label.setFont(new Font("맑은 고딕", Font.PLAIN, 20));
            label.setBounds(0, y, 1000, 32);
            if (p.isDead()) {
                label.setForeground(Color.GRAY);
            }
            add(label);
            y = y + 45;
        }

        titleButton = new JButton("타이틀로");
        titleButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        titleButton.setBounds(400, 520, 200, 50);
        titleButton.addActionListener(this);
        add(titleButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == titleButton) {
            frame.showTitle();
        }
    }
}
