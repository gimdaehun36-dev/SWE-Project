package rpg.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;

import rpg.character.PlayerCharacter;
import rpg.character.StatusType;
import rpg.run.Run;

// 휴식 화면. (양원근 담당)
//
// 3, 6, 9층을 클리어하면 보상 다음에 나온다.
// 이 화면을 만들 때 run.rest()를 불러서 실제로 회복시키고,
// 회복 전후 HP, MP를 보여준다.
public class RestPanel extends BackgroundPanel implements ActionListener {
    private GameFrame frame;
    private JButton nextButton;

    public RestPanel(GameFrame frame, Run run) {
        this.frame = frame;

        // 모닥불 그림 (크게)
        JLabel fire = new JLabel(Images.of("campfire", 96));
        fire.setBounds(45, 20, 96, 96);
        add(fire);

        JLabel title = Style.boldLabel("휴식", 42, Style.GOLD);
        title.setBounds(160, 20, 400, 60);
        add(title);

        JLabel desc = Style.label("모닥불 앞에서 잠시 쉬었습니다. HP 40%, MP 50%를 회복합니다.", 21, Style.SUB_TEXT);
        desc.setBounds(160, 78, 820, 34);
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

            JLabel picture = new JLabel(Images.of(p));
            picture.setBounds(70, y, 48, 48);
            if (p.isDead()) {
                picture.setEnabled(false);
            }
            add(picture);

            JLabel label = Style.label(text, 21, Style.TEXT);
            label.setBounds(130, y + 8, 820, 34);
            if (p.isDead()) {
                label.setForeground(Style.DEAD);
            } else if (p.hasStatus(StatusType.POISON)) {
                label.setForeground(Style.RED);
            }
            add(label);
            y = y + 55;
        }

        JLabel tip = Style.label("독은 휴식으로 풀리지 않습니다. 힐러의 정화나 해독제 보상으로만 풀 수 있습니다.", 18, Style.SUB_TEXT);
        tip.setBounds(48, 385, 920, 32);
        add(tip);

        nextButton = Style.button("다음 층으로", 24);
        nextButton.setBounds(720, 585, 235, 60);
        nextButton.addActionListener(this);
        add(nextButton);

        // 상자는 마지막에
        add(Style.box(45, 135, 910, 240));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == nextButton) {
            frame.goNextFloor();
        }
    }
}
