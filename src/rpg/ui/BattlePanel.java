package rpg.ui;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

import rpg.battle.Action;
import rpg.battle.ActionType;
import rpg.battle.BattleEngine;
import rpg.battle.BattleEvent;
import rpg.battle.EventType;
import rpg.character.Enemy;
import rpg.character.GameCharacter;
import rpg.character.PlayerCharacter;
import rpg.character.Skill;
import rpg.character.StatusEffect;
import rpg.character.StatusType;
import rpg.character.TargetType;
import rpg.run.Run;

// 전투 화면. (양원근 담당)
//
// [화면 배치] 창 크기 1000 x 700 기준, setBounds로 위치를 직접 정함
//  왼쪽 위: 우리 파티 4명 (그림, 이름, HP바, MP와 상태이상)
//  오른쪽 위: 몬스터 (그림, 이름, HP바, 상태이상)
//  가운데: 전투 로그
//  아래: 안내 문구 + 버튼들 ([공격] [스킬] [방어], 스킬 목록, 대상 목록 등)
//
// [하는 일 순서]
//  1. begin()에서 engine.start()를 부르고, 돌려받은 이벤트를 로그에 하나씩 찍는다.
//  2. 다 찍으면 지금 차례인 아군의 행동 버튼을 보여준다.
//  3. 플레이어가 고르면 Action을 만들어서 engine.submit()을 부르고, 돌려받은 이벤트를 또 찍는다.
//  4. 전투가 끝날 때까지 2~3 반복. 끝나면 [다음으로] 버튼 -> GameFrame.afterBattle()
//
// [이벤트를 한 글자씩 찍는 방법]
//  engine.submit()은 몬스터 행동까지 한 번에 다 계산해서 이벤트 리스트를 준다.
//  한 번에 다 찍으면 너무 빨라서 뭐가 일어났는지 모르니까,
//  javax.swing.Timer로 0.025초마다 한 글자씩 찍는다. (대사가 타닥타닥 나오는 느낌)
//   1. 이벤트 하나를 꺼내서 typingText에 넣는다
//   2. 타이머가 울릴 때마다 typingText의 글자를 하나씩 로그에 붙인다
//   3. 문장이 끝나면 줄을 바꾸고 잠깐 쉰다 (waitTicks)
//   4. 다음 이벤트로. 이벤트가 다 떨어지면 타이머를 멈추고 버튼을 보여준다
//  찍는 동안에는 버튼을 다 숨겨서 두 번 누르는 일이 없게 한다.
//
// [HP바를 천천히 줄이는 방법]
//  캐릭터 객체의 HP는 engine이 이미 다 바꿔놨다.
//  그래서 화면에 보이는 HP를 따로 배열(partyShownHp, enemyShownHp)에 들고 있다가
//  DAMAGE 이벤트가 나올 때마다 그만큼 빼고, HEAL이면 더한다.
//  이벤트를 다 찍고 나면 진짜 값으로 한 번 맞춘다.
//
// 이 화면은 캐릭터 HP를 직접 바꾸지 않는다. 바꾸는 건 전부 engine(김대훈 코드)이 한다.
public class BattlePanel extends BackgroundPanel implements ActionListener {
    private GameFrame frame;
    private Run run;
    private BattleEngine engine;

    private List<PlayerCharacter> party; // 화면에 보여줄 아군 4명 (예전 층에서 죽은 사람도 회색으로 보여줌)
    private List<Enemy> enemies;         // 이번 전투 몬스터 (죽어도 화면에서 안 지우고 회색으로)

    // 화면에 보이는 HP (위의 [HP바를 천천히 줄이는 방법] 참고)
    private int[] partyShownHp;
    private int[] enemyShownHp;

    // 아군 줄마다 그림, 이름, HP바, MP와 상태
    private JLabel[] partyPictures;
    private JLabel[] partyNameLabels;
    private JProgressBar[] partyHpBars;
    private JLabel[] partyInfoLabels;

    // 몬스터 줄마다 그림, 이름, HP바, 상태
    private JLabel[] enemyPictures;
    private JLabel[] enemyNameLabels;
    private JProgressBar[] enemyHpBars;
    private JLabel[] enemyInfoLabels;

    private JTextArea logArea;   // 전투 로그
    private JLabel infoLabel;    // "전사의 차례: 행동을 고르세요" 같은 안내 문구
    private JPanel buttonArea;   // 버튼들이 들어가는 곳

    private JButton attackButton = Style.button("공격", 22);
    private JButton skillButton = Style.button("스킬", 22);
    private JButton defendButton = Style.button("방어", 22);
    private JButton cancelButton = Style.button("취소", 20);
    private JButton nextButton = Style.button("다음으로", 22);

    // 스킬 목록이나 대상 목록을 고를 때 생기는 버튼들
    // choiceButtons의 i번째 버튼을 누르면 choiceSkills(또는 choiceTargets)의 i번째를 고른 것
    private List<JButton> choiceButtons = new ArrayList<>();
    private List<Skill> choiceSkills = new ArrayList<>();
    private List<GameCharacter> choiceTargets = new ArrayList<>();

    private String mode = "";       // "MAIN" 행동 고르는 중, "SKILL" 스킬 고르는 중, "TARGET" 대상 고르는 중
    private ActionType pendingType; // 대상을 고르고 나서 할 행동 (공격 또는 스킬)
    private Skill pendingSkill;     // 대상을 고르고 나서 쓸 스킬 (공격이면 null)

    // 방금 맞거나 회복한 캐릭터 이름을 잠깐 색칠하기 (데미지면 빨강, 회복이면 초록)
    private String flashName = null;
    private java.awt.Color flashColor = null;

    // 아직 화면에 안 찍은 이벤트들
    private List<BattleEvent> pendingEvents = new ArrayList<>();
    private Timer timer;

    // 한 글자씩 찍기용
    private String typingText = null; // 지금 찍고 있는 문장 (없으면 null)
    private int typingIndex = 0;      // 그 문장에서 몇 번째 글자까지 찍었는지
    private int waitTicks = 0;        // 문장 끝나고 쉬는 시간 (타이머 몇 번 동안 쉴지)

    public BattlePanel(GameFrame frame, Run run, BattleEngine engine) {
        this.frame = frame;
        this.run = run;
        this.engine = engine;

        this.party = run.getParty();
        // 전투 시작 전에는 몬스터가 다 살아있으니까 이게 이번 전투 몬스터 전부다
        this.enemies = engine.getAliveEnemies();

        // ---------- 제목 ----------
        JLabel title = Style.boldLabel("지하 " + run.getCurrentFloor() + "층 전투", 30, Style.GOLD);
        title.setBounds(30, 8, 500, 35);
        add(title);

        // ---------- 우리 파티 (왼쪽) ----------
        JLabel partyTitle = Style.boldLabel("우리 파티", 20, Style.SUB_TEXT);
        partyTitle.setBounds(35, 50, 200, 25);
        add(partyTitle);

        partyShownHp = new int[party.size()];
        partyPictures = new JLabel[party.size()];
        partyNameLabels = new JLabel[party.size()];
        partyHpBars = new JProgressBar[party.size()];
        partyInfoLabels = new JLabel[party.size()];

        for (int i = 0; i < party.size(); i++) {
            int y = 80 + i * 53; // 한 줄 높이 53 (그림이 48이라서)

            // 그림 (48 x 48)
            partyPictures[i] = new JLabel(Images.of(party.get(i)));
            partyPictures[i].setBounds(25, y, 48, 48);
            add(partyPictures[i]);

            partyNameLabels[i] = Style.boldLabel("", 20, Style.TEXT);
            partyNameLabels[i].setBounds(78, y + 10, 145, 30);
            add(partyNameLabels[i]);

            partyHpBars[i] = new JProgressBar();
            Style.hpBar(partyHpBars[i], Style.GREEN); // 초록색 HP바
            partyHpBars[i].setBounds(225, y + 11, 130, 28);
            add(partyHpBars[i]);

            partyInfoLabels[i] = Style.label("", 17, Style.SUB_TEXT);
            partyInfoLabels[i].setBounds(362, y + 10, 145, 30);
            add(partyInfoLabels[i]);
        }

        // ---------- 몬스터 (오른쪽) ----------
        JLabel enemyTitle = Style.boldLabel("몬스터", 20, Style.RED);
        enemyTitle.setBounds(530, 50, 200, 25);
        add(enemyTitle);

        enemyShownHp = new int[enemies.size()];
        enemyPictures = new JLabel[enemies.size()];
        enemyNameLabels = new JLabel[enemies.size()];
        enemyHpBars = new JProgressBar[enemies.size()];
        enemyInfoLabels = new JLabel[enemies.size()];

        for (int i = 0; i < enemies.size(); i++) {
            int y = 80 + i * 53;

            // 그림 (48 x 48)
            enemyPictures[i] = new JLabel(Images.of(enemies.get(i)));
            enemyPictures[i].setBounds(525, y, 48, 48);
            add(enemyPictures[i]);

            enemyNameLabels[i] = Style.boldLabel("", 20, Style.TEXT);
            enemyNameLabels[i].setBounds(578, y + 10, 145, 30);
            add(enemyNameLabels[i]);

            enemyHpBars[i] = new JProgressBar();
            Style.hpBar(enemyHpBars[i], Style.RED); // 빨간색 HP바
            enemyHpBars[i].setBounds(725, y + 11, 125, 28);
            add(enemyHpBars[i]);

            enemyInfoLabels[i] = Style.label("", 17, Style.SUB_TEXT);
            enemyInfoLabels[i].setBounds(857, y + 10, 120, 30);
            add(enemyInfoLabels[i]);
        }

        // ---------- 전투 로그 (가운데) ----------
        logArea = new JTextArea();
        logArea.setEditable(false); // 사용자가 글자를 못 고치게
        logArea.setFont(Style.font(22));
        logArea.setBackground(Color.BLACK);           // 대사 상자처럼 검은 배경
        logArea.setForeground(Color.WHITE);           // 흰 글자
        logArea.setMargin(new java.awt.Insets(8, 14, 8, 14)); // 글자 안쪽 여백
        JScrollPane scroll = new JScrollPane(logArea); // 로그가 길어지면 스크롤
        scroll.setBorder(javax.swing.BorderFactory.createLineBorder(Color.WHITE, 3)); // 흰 테두리
        scroll.setBounds(20, 305, 960, 225);
        add(scroll);

        // ---------- 안내 문구 ----------
        infoLabel = Style.boldLabel(" ", 24, Style.GOLD);
        infoLabel.setBounds(30, 535, 940, 36);
        add(infoLabel);

        // ---------- 버튼 영역 ----------
        // 버튼 개수가 그때그때 달라서 여기만 FlowLayout (왼쪽부터 차례대로 놓아줌)
        buttonArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonArea.setOpaque(false); // 버튼 영역은 투명하게 (배경이 보이게)
        buttonArea.setBounds(20, 575, 960, 90);
        add(buttonArea);

        // ---------- 상자 (맨 마지막에 add 해야 글자 뒤에 깔림) ----------
        add(Style.box(20, 45, 490, 255));  // 우리 파티 상자
        add(Style.box(515, 45, 465, 255)); // 몬스터 상자

        // 고정 버튼들은 처음에 한 번만 리스너 연결
        attackButton.addActionListener(this);
        skillButton.addActionListener(this);
        defendButton.addActionListener(this);
        cancelButton.addActionListener(this);
        nextButton.addActionListener(this);

        // 0.025초(25밀리초)마다 actionPerformed가 불리는 타이머 (한 글자씩 찍기용)
        timer = new Timer(25, this);

        syncShownHp();
        updateScreen();
    }

    // 전투 시작. GameFrame이 이 화면을 띄운 다음에 부른다
    public void begin() {
        logArea.append("* 지하 " + run.getCurrentFloor() + "층. 몬스터가 앞을 막아섰다!\n");
        List<BattleEvent> events = engine.start();
        playEvents(events);
    }

    // ===================================================================
    // 버튼, 타이머 처리
    // ===================================================================

    @Override
    public void actionPerformed(ActionEvent e) {
        // 1. 타이머: 한 글자 찍기
        if (e.getSource() == timer) {
            typeOneStep();
            return;
        }

        PlayerCharacter actor = engine.getCurrentActor();

        // 2. 고정 버튼들
        if (e.getSource() == attackButton) {
            pendingType = ActionType.ATTACK;
            pendingSkill = null;
            showEnemyTargets();
            return;
        }
        if (e.getSource() == skillButton) {
            showSkillList();
            return;
        }
        if (e.getSource() == defendButton) {
            doAction(new Action(ActionType.DEFEND, actor, null, null));
            return;
        }
        if (e.getSource() == cancelButton) {
            showMainButtons();
            return;
        }
        if (e.getSource() == nextButton) {
            frame.afterBattle(engine.getResult());
            return;
        }

        // 3. 스킬 목록이나 대상 목록 버튼 (몇 번째 버튼인지 찾기)
        for (int i = 0; i < choiceButtons.size(); i++) {
            if (e.getSource() == choiceButtons.get(i)) {
                if (mode.equals("SKILL")) {
                    Skill skill = choiceSkills.get(i);
                    skillChosen(actor, skill);
                } else if (mode.equals("TARGET")) {
                    GameCharacter target = choiceTargets.get(i);
                    doAction(new Action(pendingType, actor, pendingSkill, target));
                }
                return;
            }
        }
    }

    // 스킬을 골랐을 때. 스킬 종류에 따라 대상을 고르게 하거나 바로 쓴다
    private void skillChosen(PlayerCharacter actor, Skill skill) {
        pendingType = ActionType.SKILL;
        pendingSkill = skill;

        if (skill.getTargetType() == TargetType.ALL_ENEMIES) {
            // 적 전체 스킬은 대상을 안 고르고 null로 보낸다 (engine이 알아서 전부한테 씀)
            doAction(new Action(ActionType.SKILL, actor, skill, null));
        } else if (skill.getTargetType() == TargetType.ONE_ALLY) {
            showAllyTargets();
        } else {
            showEnemyTargets();
        }
    }

    // 행동을 engine에 넘기고 결과 이벤트를 찍기 시작
    private void doAction(Action action) {
        try {
            List<BattleEvent> events = engine.submit(action);
            playEvents(events);
        } catch (IllegalArgumentException ex) {
            // 원래는 버튼에서 막아서 여기 올 일이 없음. 혹시 오면 안내만 하고 다시 고르게
            infoLabel.setText("할 수 없는 행동입니다: " + ex.getMessage());
            showMainButtons();
        }
    }

    // ===================================================================
    // 이벤트 찍기
    // ===================================================================

    // 이벤트 리스트를 받아서 타이머로 하나씩 찍기 시작
    private void playEvents(List<BattleEvent> events) {
        for (int i = 0; i < events.size(); i++) {
            pendingEvents.add(events.get(i));
        }
        mode = ""; // 찍는 동안은 아무 것도 고르는 중이 아님 (▶ 표시도 안 함)
        clearButtons();
        infoLabel.setText("...");
        timer.start();
    }

    // 타이머가 울릴 때마다 한 번씩 불린다
    private void typeOneStep() {
        // 1. 문장 끝나고 쉬는 중이면 아무것도 안 함
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        // 2. 찍고 있는 문장이 있으면 다음 글자 하나 찍기
        if (typingText != null) {
            if (typingIndex < typingText.length()) {
                logArea.append(String.valueOf(typingText.charAt(typingIndex)));
                typingIndex++;
            } else {
                // 문장 끝: 줄 바꾸고 잠깐 쉬기 (25밀리초 x 8 = 0.2초)
                logArea.append("\n");
                typingText = null;
                waitTicks = 8;
            }
            // 로그 맨 아래로 스크롤
            logArea.setCaretPosition(logArea.getDocument().getLength());
            return;
        }

        // 3. 찍을 문장이 없으면 다음 이벤트 꺼내기
        if (pendingEvents.size() == 0) {
            // 이벤트도 다 떨어졌으면 끝
            timer.stop();
            afterEventsPlayed();
        } else {
            BattleEvent event = pendingEvents.remove(0);
            showEvent(event);
            typingText = event.getMessage(); // 이제부터 이 문장을 한 글자씩 찍는다
            typingIndex = 0;
        }
    }

    // 이벤트 하나를 화면에 반영 (HP바, 색칠). 글자는 typeOneStep()이 찍는다
    private void showEvent(BattleEvent event) {
        // 기본은 색칠 안 함. 데미지나 회복 이벤트일 때만 아래에서 정함
        flashName = null;

        if (event.getType() == EventType.DAMAGE) {
            changeShownHp(event.getTargetName(), -event.getAmount());
            flashName = event.getTargetName();
            flashColor = Style.RED;
        } else if (event.getType() == EventType.HEAL) {
            changeShownHp(event.getTargetName(), event.getAmount());
            flashName = event.getTargetName();
            flashColor = Style.GREEN;
        } else if (event.getType() == EventType.STATUS && event.getAmount() > 0
                && event.getMessage().contains("독으로")) {
            // 독 데미지도 STATUS 이벤트로 오는데, 이때 amount가 데미지다
            changeShownHp(event.getTargetName(), -event.getAmount());
        } else if (event.getType() == EventType.DEATH) {
            setShownHpZero(event.getTargetName());
        }

        updateScreen();
    }

    // 이벤트를 다 찍고 나서
    private void afterEventsPlayed() {
        // 진짜 값으로 한 번 맞춘다 (MP, 상태이상도 여기서 다시 그림)
        flashName = null;
        syncShownHp();
        updateScreen();

        if (engine.isOver()) {
            if (engine.getResult().isVictory()) {
                infoLabel.setText("승리! 경험치 +" + engine.getResult().getExp());
            } else {
                infoLabel.setText("전멸했습니다...");
            }
            clearButtons();
            buttonArea.add(nextButton);
            refreshButtonArea();
        } else {
            showMainButtons();
        }
    }

    // ===================================================================
    // 버튼 영역 바꾸기
    // ===================================================================

    // [공격] [스킬] [방어]
    private void showMainButtons() {
        mode = "MAIN";
        clearButtons();

        PlayerCharacter actor = engine.getCurrentActor();
        infoLabel.setText(actor.getName() + "의 차례: 행동을 고르세요");

        buttonArea.add(attackButton);
        buttonArea.add(skillButton);
        buttonArea.add(defendButton);

        // 쓸 수 있는 스킬이 하나도 없으면 스킬 버튼 끄기
        if (engine.getUsableSkills().size() == 0) {
            skillButton.setEnabled(false);
        } else {
            skillButton.setEnabled(true);
        }

        refreshButtonArea();
        updateScreen(); // 차례 표시(▶) 다시 그리기
    }

    // 스킬 목록
    private void showSkillList() {
        mode = "SKILL";
        clearButtons();
        infoLabel.setText("스킬을 고르세요");

        PlayerCharacter actor = engine.getCurrentActor();
        List<Skill> usable = engine.getUsableSkills();
        List<Skill> all = actor.getSkills();

        for (int i = 0; i < all.size(); i++) {
            Skill skill = all.get(i);
            // <html>을 쓰면 버튼 글자를 두 줄로 쓸 수 있다
            JButton b = Style.button("<html><center>" + skill.getName() + " (MP " + skill.getMpCost() + ")"
                    + "<br><font size=3>" + skill.getDescription() + "</font></center></html>", 19);
            // MP 모자라는 스킬은 회색으로 못 누르게
            if (!usable.contains(skill)) {
                b.setEnabled(false);
            }
            b.addActionListener(this);
            buttonArea.add(b);
            choiceButtons.add(b);
            choiceSkills.add(skill);
        }

        buttonArea.add(cancelButton);
        refreshButtonArea();
    }

    // 적 고르기
    private void showEnemyTargets() {
        mode = "TARGET";
        clearButtons();
        infoLabel.setText("공격할 몬스터를 고르세요");

        List<Enemy> alive = engine.getAliveEnemies();
        for (int i = 0; i < alive.size(); i++) {
            Enemy enemy = alive.get(i);
            JButton b = Style.button(enemy.getName() + " (HP " + enemy.getHp() + ")", 20);
            b.addActionListener(this);
            buttonArea.add(b);
            choiceButtons.add(b);
            choiceTargets.add(enemy);
        }

        buttonArea.add(cancelButton);
        refreshButtonArea();
    }

    // 아군 고르기 (힐, 정화)
    private void showAllyTargets() {
        mode = "TARGET";
        clearButtons();
        infoLabel.setText("누구에게 쓸까요?");

        List<PlayerCharacter> alive = run.getAliveMembers();
        for (int i = 0; i < alive.size(); i++) {
            PlayerCharacter p = alive.get(i);
            JButton b = Style.button(p.getName() + " (HP " + p.getHp() + "/" + p.getMaxHp() + ")", 20);
            b.addActionListener(this);
            buttonArea.add(b);
            choiceButtons.add(b);
            choiceTargets.add(p);
        }

        buttonArea.add(cancelButton);
        refreshButtonArea();
    }

    // 버튼 영역 비우기
    private void clearButtons() {
        buttonArea.removeAll();
        choiceButtons.clear();
        choiceSkills.clear();
        choiceTargets.clear();
        refreshButtonArea();
    }

    // 버튼을 넣거나 뺀 다음에는 이걸 불러야 화면에 반영된다
    private void refreshButtonArea() {
        buttonArea.revalidate();
        buttonArea.repaint();
    }

    // ===================================================================
    // 화면에 보이는 HP, 이름, 상태 그리기
    // ===================================================================

    // 화면 HP를 진짜 HP로 맞춘다
    private void syncShownHp() {
        for (int i = 0; i < party.size(); i++) {
            partyShownHp[i] = party.get(i).getHp();
        }
        for (int i = 0; i < enemies.size(); i++) {
            enemyShownHp[i] = enemies.get(i).getHp();
        }
    }

    // 이름으로 캐릭터를 찾아서 화면 HP를 diff만큼 바꾼다 (데미지면 마이너스)
    private void changeShownHp(String name, int diff) {
        for (int i = 0; i < party.size(); i++) {
            if (party.get(i).getName().equals(name)) {
                partyShownHp[i] = partyShownHp[i] + diff;
                if (partyShownHp[i] < 0) {
                    partyShownHp[i] = 0;
                }
                if (partyShownHp[i] > party.get(i).getMaxHp()) {
                    partyShownHp[i] = party.get(i).getMaxHp();
                }
            }
        }
        for (int i = 0; i < enemies.size(); i++) {
            if (enemies.get(i).getName().equals(name)) {
                enemyShownHp[i] = enemyShownHp[i] + diff;
                if (enemyShownHp[i] < 0) {
                    enemyShownHp[i] = 0;
                }
                if (enemyShownHp[i] > enemies.get(i).getMaxHp()) {
                    enemyShownHp[i] = enemies.get(i).getMaxHp();
                }
            }
        }
    }

    // 죽은 캐릭터 화면 HP를 0으로
    private void setShownHpZero(String name) {
        for (int i = 0; i < party.size(); i++) {
            if (party.get(i).getName().equals(name)) {
                partyShownHp[i] = 0;
            }
        }
        for (int i = 0; i < enemies.size(); i++) {
            if (enemies.get(i).getName().equals(name)) {
                enemyShownHp[i] = 0;
            }
        }
    }

    // 이름, HP바, MP, 상태이상 전부 다시 그리기
    private void updateScreen() {
        PlayerCharacter current = null;
        if (mode.equals("MAIN") || mode.equals("SKILL") || mode.equals("TARGET")) {
            current = engine.getCurrentActor();
        }

        for (int i = 0; i < party.size(); i++) {
            PlayerCharacter p = party.get(i);

            // 지금 차례인 사람은 이름 앞에 ▶
            String name = p.getName() + " Lv." + p.getLevel();
            if (p == current) {
                name = "▶ " + name;
            }
            partyNameLabels[i].setText(name);

            partyHpBars[i].setMaximum(p.getMaxHp());
            partyHpBars[i].setValue(partyShownHp[i]);
            partyHpBars[i].setString(partyShownHp[i] + "/" + p.getMaxHp());

            partyInfoLabels[i].setText("MP " + p.getMp() + "/" + p.getMaxMp() + " " + statusText(p));

            // 글자색: 죽었으면 회색, 방금 맞거나 회복했으면 빨강/초록, 지금 차례면 금색
            // (그림도 setEnabled(false) 하면 자동으로 회색이 됨)
            if (partyShownHp[i] <= 0) {
                partyNameLabels[i].setForeground(Style.DEAD);
                partyInfoLabels[i].setText("사망");
                partyPictures[i].setEnabled(false);
            } else if (p.getName().equals(flashName)) {
                partyNameLabels[i].setForeground(flashColor);
                partyPictures[i].setEnabled(true);
            } else if (p == current) {
                partyNameLabels[i].setForeground(Style.GOLD);
                partyPictures[i].setEnabled(true);
            } else {
                partyNameLabels[i].setForeground(Style.TEXT);
                partyPictures[i].setEnabled(true);
            }
        }

        for (int i = 0; i < enemies.size(); i++) {
            Enemy en = enemies.get(i);

            enemyNameLabels[i].setText(en.getName());

            enemyHpBars[i].setMaximum(en.getMaxHp());
            enemyHpBars[i].setValue(enemyShownHp[i]);
            enemyHpBars[i].setString(enemyShownHp[i] + "/" + en.getMaxHp());

            enemyInfoLabels[i].setText(statusText(en));

            if (enemyShownHp[i] <= 0) {
                enemyNameLabels[i].setForeground(Style.DEAD);
                enemyInfoLabels[i].setText("쓰러짐");
                enemyPictures[i].setEnabled(false);
            } else if (en.getName().equals(flashName)) {
                enemyNameLabels[i].setForeground(flashColor);
                enemyPictures[i].setEnabled(true);
            } else {
                enemyNameLabels[i].setForeground(Style.TEXT);
                enemyPictures[i].setEnabled(true);
            }
        }
    }

    // 상태이상을 글자로. 예) "독2 방어"
    private String statusText(GameCharacter c) {
        String text = "";
        List<StatusEffect> list = c.getStatuses();
        for (int i = 0; i < list.size(); i++) {
            StatusEffect s = list.get(i);
            if (s.getType() == StatusType.POISON) {
                text = text + "독" + s.getRemainingTurns() + " ";
            } else if (s.getType() == StatusType.STUN) {
                text = text + "기절 ";
            } else if (s.getType() == StatusType.DEFEND) {
                text = text + "방어 ";
            }
        }
        return text;
    }
}
