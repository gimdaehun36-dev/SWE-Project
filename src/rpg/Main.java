package rpg;

import rpg.ui.GameFrame;

// 프로그램 시작점.
//
// 하는 일은 게임 창(GameFrame)을 하나 만들어서 띄우는 것뿐이다.
// 실제 게임 진행은 GameFrame 안에서 화면을 바꿔가며 일어난다.
public class Main {
    public static void main(String[] args) {
        GameFrame frame = new GameFrame();
        frame.setVisible(true); // 이걸 해야 창이 실제로 보인다
    }
}
