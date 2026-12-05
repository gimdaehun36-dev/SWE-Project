package rpg.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import rpg.character.PlayerCharacter;
import rpg.character.StatusType;
import rpg.run.Run;

// 휴식 화면. (양원근 담당)
//
// 3, 6, 9층을 클리어하면 보상 다음에 나온다.
// 이 화면을 만들 때 run.rest()를 불러서 실제로 회복시키고,
// 회복 전후 HP, MP를 보여준다.
public class RestPanel extends JPanel implements ActionListener {
    private GameFrame frame;
    private JButton nextButton;

    public RestPanel(GameFrame frame, Run run) {
        this.frame = frame;

        setLayout(null);

        JLabel title = new JLabel("휴식");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 32));
        title.setBounds(50, 30, 400, 50);
        add(title);

        JLabel desc = new JLabel("모닥불 앞에서 쉬었습니다. HP 40%, MP 50%를 회복합니다.");
        desc.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        desc.setBounds(50, 90, 800, 30);
        add(desc);

        List<PlayerCharacter> party = run.getParty();

        // 회복하기 전 HP, MP를 적어둔다 (나중에 "50 -> 98" 처럼 보여주려고)
        int[] hpBefore = new int[party.size()];
        int[] mpBefore = new int[party.size()];
        for (int i = 0; i < party.size(); i++) {
            hpBefore[i] = party.get(i).getHp();
            mpBefore[i] = party.get(i).getMp();
        }

        // 실제로 회복
        run.rest();

        // 전후 비교해서 보여주기
        int y = 150;
        for (int i = 0; i < party.size(); i++) {
            PlayerCharacter p = party.get(i);
            String text;
            if (p.isDead()) {
                text = p.getName() + "   (사망: 휴식으로 살아나지 않습니다)";
            } else {
                text = p.getName()
                        + "   HP " + hpBefore[i] + " → " + p.getHp() + " (+" + (p.getHp() - hpBefore[i]) + ")"
                        + "   MP " + mpBefore[i] + " → " + p.getMp() + " (+" + (p.getMp() - mpBefore[i]) + ")";
                if (p.hasStatus(StatusType.POISON)) {
                    text = text + "   [독이 아직 남아있음]";
                }
            }
            JLabel label = new JLabel(text);
            label.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
            label.setBounds(70, y, 880, 30);
            if (p.isDead()) {
                label.setForeground(Color.GRAY);
            }
            add(label);
            y = y + 45;
        }

        JLabel tip = new JLabel("독은 휴식으로 풀리지 않습니다. 힐러의 정화나 해독제 보상으로만 풀 수 있습니다.");
        tip.setFont(new Font("맑은 고딕", Font.PLAIN, 15));
        tip.setForeground(Color.DARK_GRAY);
        tip.setBounds(50, 360, 900, 30);
        add(tip);

        nextButton = new JButton("다음 층으로");
        nextButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        nextButton.setBounds(750, 560, 200, 50);
        nextButton.addActionListener(this);
        add(nextButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == nextButton) {
            frame.goNextFloor();
        }
    }
}
