package rpg.ui;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import rpg.character.PlayerCharacter;
import rpg.run.Reward;
import rpg.run.Run;

// 보상 선택 화면. (양원근 담당)
//
// 전투에서 이기면 나온다.
//  - 얻은 경험치, 파티 상태 (레벨업 했는지 여기서 보임)
//  - 보상 3개 버튼. 하나 누르면 적용하고 다음 화면으로
public class RewardPanel extends JPanel implements ActionListener {
    private GameFrame frame;
    private Run run;
    private List<Reward> rewards;              // 고를 수 있는 보상 3개
    private JButton[] rewardButtons = new JButton[3];

    // exp: 이번 전투에서 1명당 받은 경험치 (화면에 보여주기만 함)
    public RewardPanel(GameFrame frame, Run run, List<Reward> rewards, int exp) {
        this.frame = frame;
        this.run = run;
        this.rewards = rewards;

        setLayout(null);

        JLabel title = new JLabel("지하 " + run.getCurrentFloor() + "층 승리!");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 32));
        title.setBounds(50, 30, 600, 50);
        add(title);

        JLabel expLabel = new JLabel("살아남은 아군이 경험치 " + exp + "씩 얻었습니다.");
        expLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        expLabel.setBounds(50, 85, 700, 30);
        add(expLabel);

        // ---------- 파티 상태 ----------
        List<PlayerCharacter> party = run.getParty();
        int y = 130;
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
            JLabel label = new JLabel(text);
            label.setFont(new Font("맑은 고딕", Font.PLAIN, 17));
            label.setBounds(70, y, 850, 28);
            add(label);
            y = y + 35;
        }

        // ---------- 보상 버튼 3개 ----------
        JLabel chooseLabel = new JLabel("보상을 하나 고르세요");
        chooseLabel.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        chooseLabel.setBounds(50, 300, 500, 35);
        add(chooseLabel);

        for (int i = 0; i < 3; i++) {
            Reward r = rewards.get(i);
            // <html>을 쓰면 버튼 글자를 두 줄로 쓸 수 있다
            rewardButtons[i] = new JButton("<html><center><font size=5><b>" + r.getName() + "</b></font>"
                    + "<br><br>" + r.getDescription() + "</center></html>");
            rewardButtons[i].setFont(new Font("맑은 고딕", Font.PLAIN, 16));
            rewardButtons[i].setBounds(80 + i * 290, 360, 250, 140);
            rewardButtons[i].addActionListener(this);
            add(rewardButtons[i]);
        }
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
