package view;

import model.Elder;

/**
 * 현재 선택된 어르신(프로필)을 화면 간에 계속 들고 다니지 않아도 되게
 * 전역으로 기억해두는 싱글턴. 클래스설계서의 SessionContext에 대응.
 *
 * TODO: 관리자 로그인 시설 정보(Facility)도 필요해지면 currentFacility 필드 추가.
 */
public class SessionContext {

    private static final SessionContext INSTANCE = new SessionContext();

    private Elder currentMember;

    private SessionContext() {
    }

    public static SessionContext getInstance() {
        return INSTANCE;
    }

    public void setCurrentMember(Elder m) {
        this.currentMember = m;
    }

    public Elder getCurrentMember() {
        return currentMember;
    }
}
