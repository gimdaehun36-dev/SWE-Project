package rpg.ui;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.UIManager;

// 화면 꾸미기용 색, 글꼴, 버튼 모음. (양원근 담당)
//
// 모든 화면이 같은 색과 글꼴을 쓰게 하려고 한 곳에 모았다.
// 색을 바꾸고 싶으면 여기 숫자만 바꾸면 모든 화면이 같이 바뀐다.
//
// 사용 예)
//  JLabel title = Style.boldLabel("지하 1층", 30, Style.GOLD);
//  JButton b = Style.button("새 게임", 20);
public class Style {

    // ---------- 색 (빨강, 초록, 파랑 0~255) ----------
    public static final Color BACK = new Color(24, 22, 30);         // 배경 (배경 그림이 없을 때)
    public static final Color BOX = new Color(38, 35, 50);          // 상자 안쪽
    public static final Color BOX_LINE = new Color(95, 88, 125);    // 상자 테두리
    public static final Color TEXT = new Color(235, 230, 220);      // 기본 글자 (밝은 색)
    public static final Color SUB_TEXT = new Color(165, 160, 180);  // 설명 글자 (조금 어두운 색)
    public static final Color GOLD = new Color(240, 200, 90);       // 강조 (제목, 지금 차례)
    public static final Color RED = new Color(235, 90, 80);         // 몬스터, 데미지
    public static final Color GREEN = new Color(100, 210, 120);     // 회복
    public static final Color DEAD = new Color(105, 100, 112);      // 죽은 캐릭터
    public static final Color BUTTON = new Color(72, 60, 105);      // 버튼
    public static final Color BUTTON_LINE = new Color(160, 140, 210);

    // 프로그램 시작할 때 한 번 부른다 (Main에서)
    // HP바 글자색, 버튼 눌렀을 때 색 같은 Swing 기본 설정을 바꾼다
    public static void setup() {
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE); // HP바 채워진 부분 위 글자
        UIManager.put("ProgressBar.selectionBackground", Color.WHITE); // HP바 빈 부분 위 글자
        UIManager.put("Button.select", new Color(110, 95, 160));        // 버튼 누르고 있을 때
        UIManager.put("Button.disabledText", new Color(120, 115, 130)); // 못 누르는 버튼 글자
    }

    // ---------- 글꼴 ----------
    public static Font font(int size) {
        return new Font("맑은 고딕", Font.PLAIN, size);
    }

    public static Font boldFont(int size) {
        return new Font("맑은 고딕", Font.BOLD, size);
    }

    // ---------- 글자 ----------
    public static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size));
        label.setForeground(color);
        return label;
    }

    public static JLabel boldLabel(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(boldFont(size));
        label.setForeground(color);
        return label;
    }

    // ---------- 버튼 ----------
    public static JButton button(String text, int size) {
        JButton b = new JButton(text);
        b.setFont(boldFont(size));
        b.setBackground(BUTTON);
        b.setForeground(TEXT);
        b.setFocusPainted(false); // 눌렀을 때 생기는 점선 테두리 없애기
        // 테두리: 바깥쪽 선 2픽셀 + 안쪽 여백
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BUTTON_LINE, 2),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        return b;
    }

    // ---------- 상자 (구역 나누는 어두운 네모) ----------
    // 주의: 상자는 다른 글자, 그림보다 "나중에" add 해야 뒤에 깔린다.
    //       (Swing은 먼저 add 한 게 위에 그려짐)
    public static JPanel box(int x, int y, int width, int height) {
        JPanel box = new JPanel();
        box.setBackground(BOX);
        box.setBorder(BorderFactory.createLineBorder(BOX_LINE, 2));
        box.setBounds(x, y, width, height);
        return box;
    }

    // ---------- HP바 ----------
    public static void hpBar(JProgressBar bar, Color color) {
        bar.setStringPainted(true);                       // 바 위에 "98/120" 글자 표시
        bar.setForeground(color);                         // 채워진 부분 색
        bar.setBackground(new Color(60, 55, 72));         // 빈 부분 색
        bar.setBorder(BorderFactory.createLineBorder(BOX_LINE));
        bar.setFont(boldFont(15));
    }
}
