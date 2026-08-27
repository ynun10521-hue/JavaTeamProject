package view;
 
import model.Elder;
 
/**
 * 현재 로그인한 관리자(admin_id)와 선택된 어르신을 전역으로 기억해두는 싱글턴.
 * 클래스설계서의 SessionContext에 대응.
 */
public class SessionContext {
 
    private static final SessionContext INSTANCE = new SessionContext();
 
    private Elder currentMember;
    private Integer currentAdminId;
    private String currentFacilityName;
 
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

    public void setCurrentAdminId(Integer adminId) {
        this.currentAdminId = adminId;

        // 🔴 이 코드를 꼭 추가하세요! 관리자 ID가 1로 바뀌는 순간 범인의 멱살을 잡습니다.
        if (adminId != null && adminId == 1) {
            System.out.println("🚨 [범인 검거] 누가 adminId를 1로 바꿨나?! 스택 트레이스 출력:");
            new Throwable().printStackTrace();
        }
    }
 
    public Integer getCurrentAdminId() {
        return currentAdminId;
    }

}
 
