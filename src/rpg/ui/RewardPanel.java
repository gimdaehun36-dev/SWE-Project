package rpg.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;

import rpg.character.PlayerCharacter;
import rpg.run.Reward;
import rpg.run.Run;

// 보상 선택 화면. (양원근 담당)
//
// 전투에서 이기면 나온다.
//  - 얻은 경험치, 파티 상태 (레벨업 했는지 여기서 보임)
//  - 보상 3개 버튼. 하나 누르면 적용하고 다음 화면으로
public class RewardPanel extends BackgroundPanel implements ActionListener {
    private GameFrame frame;
    private Run run;
    private List<Reward> rewards;              // 고를 수 있는 보상 3개
    private JButton[] rewardButtons = new JButton[3];

    // exp: 이번 전투에서 1명당 받은 경험치 (화면에 보여주기만 함)
    public RewardPanel(GameFrame frame, Run run, List<Reward> rewards, int exp) {
        this.frame = frame;
        this.run = run;
        this.rewards = rewards;

        JLabel title = Style.boldLabel("지하 " + run.getCurrentFloor() + "층 승리!", 42, Style.GOLD);
        title.setBounds(45, 15, 600, 60);
        add(title);

        JLabel expLabel = Style.label("살아남은 아군이 경험치 " + exp + "씩 얻었습니다.", 21, Style.SUB_TEXT);
        expLabel.setBounds(48, 72, 700, 34);
        add(expLabel);

        // ---------- 파티 상태 ----------
        List<PlayerCharacter> party = run.getParty();
        int y = 128;
        for (int i = 0; i < party.size(); i++) {
            PlayerCharacter p = party.get(i);
            String text;
            if (p.isDead()) {
                text = p.getName() + "   (사망)";
            } else {
                text = p.getName() + "   Lv." + p.getLevel()
                        + "   경험치 " + p.getExp() + "/" + p.getExpToNextLevel()
                        + "   HP " + p.getHp() + "/" + p.getMaxHp()
                        + "   MP " + p.getMp() + "/" + p.getMaxMp();
            }

            JLabel picture = new JLabel(Images.of(p, 32)); // 작은 그림 32 x 32
            picture.setBounds(70, y, 32, 32);
            if (p.isDead()) {
                picture.setEnabled(false);
            }
            add(picture);

            JLabel label = Style.label(text, 21, Style.TEXT);
            if (p.isDead()) {
                label.setForeground(Style.DEAD);
            }
            label.setBounds(115, y, 830, 32);
            add(label);
            y = y + 38;
        }

        // ---------- 보상 버튼 3개 ----------
        JLabel chooseLabel = Style.boldLabel("보상을 하나 고르세요", 26, Style.TEXT);
        chooseLabel.setBounds(48, 300, 500, 40);
        add(chooseLabel);

        for (int i = 0; i < 3; i++) {
            Reward r = rewards.get(i);
            // <html>을 쓰면 버튼 글자를 두 줄로 쓸 수 있다
            rewardButtons[i] = Style.button("<html><center><font size=7>" + r.getName() + "</font>"
                    + "<br><br>" + r.getDescription() + "</center></html>", 21);
            rewardButtons[i].setBounds(60 + i * 300, 360, 275, 180);
            rewardButtons[i].addActionListener(this);
            add(rewardButtons[i]);
        }

        // 상자는 마지막에
        add(Style.box(45, 115, 910, 170));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        for (int i = 0; i < 3; i++) {
            if (e.getSource() == rewardButtons[i]) {
                run.chooseReward(rewards.get(i));
                frame.afterReward();
                return;
            }
        }
    }
}
