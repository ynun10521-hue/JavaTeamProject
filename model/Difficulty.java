package model;

import java.io.Serializable;

/**
 * 모든 미니게임이 공통으로 쓰는 난이도.
 * 게임마다 실제 격자크기/제한시간/목표개수 같은 세부값은 다르므로,
 * 그 매핑은 각 게임(FocusPanel 등) 안에서 별도로 관리함.
 */
public enum Difficulty implements Serializable {
    EASY,
    NORMAL,
    HARD
}
