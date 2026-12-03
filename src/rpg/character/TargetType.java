package rpg.character;

// 스킬을 누구한테 쓰는지.
//
// 화면(양원근)은 이걸 보고 대상 고르는 화면을 띄울지 정한다.
//  - ONE_ENEMY   : 적 중에 1명 고르게 하기
//  - ALL_ENEMIES : 고를 필요 없음. 살아있는 적 전부를 대상으로 바로 실행
//  - ONE_ALLY    : 아군 중에 1명 고르게 하기 (죽은 아군은 못 고르게)
public enum TargetType {
    ONE_ENEMY,   // 적 1명 (강타, 파이어볼, 독칼, 급소 찌르기)
    ALL_ENEMIES, // 적 전체 (휩쓸기, 블리자드)
    ONE_ALLY     // 아군 1명 (힐, 정화)
}
