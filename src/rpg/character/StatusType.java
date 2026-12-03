package rpg.character;

// 상태이상 종류. (명세서 3번 전투 규칙)
//
//            효과                              지속    전투 끝나면
//  POISON    자기 차례 시작 때 최대HP 8% 데미지   3턴    안 풀림 (다음 층까지 감)
//  STUN      자기 차례 한 번 건너뜀              1턴    풀림
//  DEFEND    방어력 2배                         다음 자기 차례까지   풀림
public enum StatusType {
    POISON, // 독
    STUN,   // 기절
    DEFEND  // 방어 (방어 행동을 하면 붙음)
}
