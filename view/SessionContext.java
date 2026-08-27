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
    }
 
    public Integer getCurrentAdminId() {
        return currentAdminId;
    }

}
 
