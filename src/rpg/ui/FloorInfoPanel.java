package rpg.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import rpg.character.Enemy;
import rpg.character.PlayerCharacter;
import rpg.character.StatusType;
import rpg.run.Run;

// 층 정보 화면. (양원근 담당)
//
// 전투에 들어가기 전에 보여주는 화면이다.
//  - 지금 몇 층인지
//  - 우리 파티 4명의 상태 (죽은 사람은 회색)
//  - 이번 층에 나오는 몬스터
//  - [전투 시작] 버튼
//
// 층이 바뀔 때마다 GameFrame이 이 화면을 새로 만든다. (내용을 다시 그리기 귀찮아서 그냥 새로 만듦)
public class FloorInfoPanel extends JPanel implements ActionListener {
    private GameFrame frame;
    private Run run;
    private JButton battleButton; // 전투 시작
    private JButton titleButton;  // 타이틀로

    public FloorInfoPanel(GameFrame frame, Run run) {
        this.frame = frame;
        this.run = run;

        setLayout(null);

        // ---------- 몇 층인지 ----------
        JLabel floorLabel = new JLabel("지하 " + run.getCurrentFloor() + "층");
        floorLabel.setFont(new Font("맑은 고딕", Font.BOLD, 32));
        floorLabel.setBounds(50, 30, 400, 50);
        add(floorLabel);

        // ---------- 우리 파티 ----------
        JLabel partyTitle = new JLabel("우리 파티");
        partyTitle.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        partyTitle.setBounds(50, 100, 300, 30);
        add(partyTitle);

        List<PlayerCharacter> party = run.getParty();
        int y = 135; // 첫 줄 높이. 한 명 쓸 때마다 50씩 내려감 (그림 높이 48)
        for (int i = 0; i < party.size(); i++) {
            PlayerCharacter p = party.get(i);

            String text = p.getName()
                    + "   Lv." + p.getLevel()
                    + "   HP " + p.getHp() + "/" + p.getMaxHp()
                    + "   MP " + p.getMp() + "/" + p.getMaxMp()
                    + "   공격 " + p.getAttack()
                    + "   방어 " + p.getDefense()
                    + "   속도 " + p.getSpeed();

            if (p.isDead()) {
                text = text + "   (사망)";
            } else if (p.hasStatus(StatusType.POISON)) {
                text = text + "   [독]"; // 예전 층에서 걸린 독이 남아 있으면 표시
            }

            // 그림
            JLabel picture = new JLabel(Images.of(p));
            picture.setBounds(60, y, 48, 48);
            if (p.isDead()) {
                picture.setEnabled(false); // 죽은 사람은 그림도 회색
            }
            add(picture);

            JLabel label = new JLabel(text);
            label.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
            label.setBounds(120, y + 10, 850, 30);
            if (p.isDead()) {
                label.setForeground(Color.GRAY); // 죽은 사람은 회색
            }
            add(label);

            y = y + 50;
        }

        // ---------- 이번 층 몬스터 ----------
        JLabel enemyTitle = new JLabel("이번 층 몬스터");
        enemyTitle.setFont(new Font("맑은 고딕", Font.BOLD, 22));
        enemyTitle.setBounds(50, 345, 300, 30);
        add(enemyTitle);

        List<Enemy> enemies = run.makeEnemies();
        y = 380;
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = enemies.get(i);

            String text = e.getName()
                    + "   HP " + e.getMaxHp()
                    + "   공격 " + e.getAttack()
                    + "   방어 " + e.getDefense()
                    + "   속도 " + e.getSpeed();

            JLabel picture = new JLabel(Images.of(e));
            picture.setBounds(60, y, 48, 48);
            add(picture);

            JLabel label = new JLabel(text);
            label.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
            label.setForeground(new Color(180, 0, 0)); // 몬스터는 빨간색
            label.setBounds(120, y + 10, 850, 30);
            add(label);

            y = y + 50;
        }

        // ---------- 버튼 ----------
        battleButton = new JButton("전투 시작");
        battleButton.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        battleButton.setBounds(600, 560, 180, 50);
        battleButton.addActionListener(this);
        add(battleButton);

        titleButton = new JButton("타이틀로");
        titleButton.setFont(new Font("맑은 고딕", Font.PLAIN, 18));
        titleButton.setBounds(800, 560, 150, 50);
        titleButton.addActionListener(this);
        add(titleButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == battleButton) {
            frame.startBattle();
        } else if (e.getSource() == titleButton) {
            frame.showTitle();
        }
    }
}
