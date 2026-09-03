package view;
 
import model.Elder;
 
/**
 * 현재 로그인한 관리자(admin_id)와 선택된 어르신을 전역으로 기억해두는 싱글턴.
 * 클래스설계서의 SessionContext에 대응.
 */
public class SessionContext {
 
    private static final SessionContext INSTANCE = new SessionContext();
 
    // 기존 변수들 유지
    private Elder currentMember;
    private Integer currentAdminId;
    private String currentFacilityName;

    // 보호자 및 권한 구분을 위해 추가된 변수들
    private String role = "ADMIN";     // 권한 ("ADMIN" 또는 "GUARDIAN"), 기본값 관리자
    private int currentSeniorId = -1;  // 보호자와 연결된 어르신 ID
    private String currentSeniorName;  // 보호자와 연결된 어르신 이름
 
    private SessionContext() {
    }
 
    public static SessionContext getInstance() {
        return INSTANCE;
    }
 
    // =========================================================
    // 기존 메서드 유지
    // =========================================================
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

    public void setCurrentFacilityName(String currentFacilityName) {
        this.currentFacilityName = currentFacilityName;
    }

    public String getCurrentFacilityName() {
        return currentFacilityName;
    }

    // =========================================================
    // 새롭게 추가된 권한 및 보호자용 메서드
    // =========================================================
    public String getRole() { 
        return role; 
    }
    public void setRole(String role) { 
        this.role = role; 
    }

    public int getCurrentSeniorId() { 
        return currentSeniorId; 
    }
    public void setCurrentSeniorId(int currentSeniorId) { 
        this.currentSeniorId = currentSeniorId; 
    }

    public String getCurrentSeniorName() { 
        return currentSeniorName; 
    }
    public void setCurrentSeniorName(String currentSeniorName) { 
        this.currentSeniorName = currentSeniorName; 
    }
    
    private int adminId;

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }
}