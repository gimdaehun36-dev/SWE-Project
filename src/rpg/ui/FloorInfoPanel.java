package rpg.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;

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
public class FloorInfoPanel extends BackgroundPanel implements ActionListener {
    private GameFrame frame;
    private Run run;
    private JButton battleButton; // 전투 시작
    private JButton titleButton;  // 타이틀로

    public FloorInfoPanel(GameFrame frame, Run run) {
        this.frame = frame;
        this.run = run;

        // ---------- 몇 층인지 ----------
        JLabel floorLabel = Style.boldLabel("지하 " + run.getCurrentFloor() + "층", 42, Style.GOLD);
        floorLabel.setBounds(45, 18, 400, 60);
        add(floorLabel);

        if (run.getCurrentFloor() == 10) {
            JLabel warning = Style.boldLabel("마지막 층입니다. 무언가 거대한 것이 기다리고 있습니다...", 20, Style.RED);
            warning.setBounds(230, 35, 720, 34);
            add(warning);
        }

        // ---------- 우리 파티 ----------
        JLabel partyTitle = Style.boldLabel("우리 파티", 24, Style.TEXT);
        partyTitle.setBounds(60, 93, 300, 34);
        add(partyTitle);

        List<PlayerCharacter> party = run.getParty();
        int y = 130; // 첫 줄 높이. 한 명 쓸 때마다 50씩 내려감 (그림 높이 48)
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
            picture.setBounds(70, y, 48, 48);
            if (p.isDead()) {
                picture.setEnabled(false); // 죽은 사람은 그림도 회색
            }
            add(picture);

            JLabel label = Style.label(text, 22, Style.TEXT);
            label.setBounds(130, y + 8, 820, 34);
            if (p.isDead()) {
                label.setForeground(Style.DEAD); // 죽은 사람은 회색
            }
            add(label);

            y = y + 50;
        }

        // ---------- 이번 층 몬스터 ----------
        JLabel enemyTitle = Style.boldLabel("이번 층 몬스터", 24, Style.RED);
        enemyTitle.setBounds(60, 353, 300, 34);
        add(enemyTitle);

        List<Enemy> enemies = run.makeEnemies();
        y = 390;
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = enemies.get(i);

            String text = e.getName()
                    + "   HP " + e.getMaxHp()
                    + "   공격 " + e.getAttack()
                    + "   방어 " + e.getDefense()
                    + "   속도 " + e.getSpeed();

            JLabel picture = new JLabel(Images.of(e));
            picture.setBounds(70, y, 48, 48);
            add(picture);

            JLabel label = Style.label(text, 22, Style.TEXT);
            label.setBounds(130, y + 8, 820, 34);
            add(label);

            y = y + 50;
        }

        // ---------- 버튼 ----------
        battleButton = Style.button("전투 시작", 24);
        battleButton.setBounds(570, 585, 200, 60);
        battleButton.addActionListener(this);
        add(battleButton);

        titleButton = Style.button("타이틀로", 22);
        titleButton.setBounds(785, 585, 170, 60);
        titleButton.addActionListener(this);
        add(titleButton);

        // ---------- 상자 (맨 마지막에 add 해야 글자 뒤에 깔림) ----------
        add(Style.box(45, 88, 910, 250));  // 파티 상자
        add(Style.box(45, 348, 910, 200)); // 몬스터 상자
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
