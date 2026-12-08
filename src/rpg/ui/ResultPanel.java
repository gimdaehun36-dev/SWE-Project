package rpg.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import rpg.character.PlayerCharacter;
import rpg.run.Run;

// 결과 화면. (양원근 담당)
//
// 10층 보스를 잡았거나(클리어) 파티가 전멸했을 때(게임 오버) 나온다.
// 도달한 층과 파티 최종 상태를 보여주고 타이틀로 돌아간다.
public class ResultPanel extends BackgroundPanel implements ActionListener {
    private GameFrame frame;
    private JButton titleButton;

    // cleared: 클리어면 true, 게임 오버면 false
    public ResultPanel(GameFrame frame, Run run, boolean cleared) {
        this.frame = frame;

        JLabel title;
        if (cleared) {
            title = Style.boldLabel("클리어!", 68, Style.GOLD);
        } else {
            title = Style.boldLabel("게임 오버", 68, Style.RED);
        }
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBounds(0, 40, 1000, 90);
        add(title);

        String floorText;
        if (cleared) {
            floorText = "지하 10층의 드래곤을 쓰러뜨렸습니다!";
        } else {
            floorText = "지하 " + run.getCurrentFloor() + "층에서 파티가 전멸했습니다.";
        }
        JLabel floorLabel = Style.label(floorText, 24, Style.TEXT);
        floorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        floorLabel.setBounds(0, 135, 1000, 40);
        add(floorLabel);

        // ---------- 파티 최종 상태 (그림 + 글자, 가로로 4명) ----------
        List<PlayerCharacter> party = run.getParty();
        for (int i = 0; i < party.size(); i++) {
            PlayerCharacter p = party.get(i);
            int x = 110 + i * 200;

            JLabel picture = new JLabel(Images.of(p, 96));
            picture.setBounds(x + 52, 215, 96, 96);
            if (p.isDead()) {
                picture.setEnabled(false); // 죽었으면 회색
            }
            add(picture);

            JLabel name = Style.boldLabel(p.getName() + "  Lv." + p.getLevel(), 22, Style.TEXT);
            name.setHorizontalAlignment(SwingConstants.CENTER);
            name.setBounds(x, 318, 200, 32);
            add(name);

            String state;
            if (p.isDead()) {
                state = "사망";
            } else {
                state = "생존 (HP " + p.getHp() + "/" + p.getMaxHp() + ")";
            }
            JLabel stateLabel = Style.label(state, 18, Style.SUB_TEXT);
            if (p.isDead()) {
                stateLabel.setForeground(Style.DEAD);
                name.setForeground(Style.DEAD);
            }
            stateLabel.setHorizontalAlignment(SwingConstants.CENTER);
            stateLabel.setBounds(x, 352, 200, 30);
            add(stateLabel);
        }

        titleButton = Style.button("타이틀로", 26);
        titleButton.setBounds(370, 515, 260, 64);
        titleButton.addActionListener(this);
        add(titleButton);

        // 상자는 마지막에
        add(Style.box(100, 195, 800, 200));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == titleButton) {
            frame.showTitle();
        }
    }
}
