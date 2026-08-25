package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 보호자 정보. DB의 user_guardian 테이블에 그대로 대응.
 * guardian_id(PK), senior_id(FK), name, login_id(전화번호=로그인 아이디), login_pw, created_at
 * - 프로필 사진 없음 (이름/전화번호/비밀번호만 관리)
 */
public class Guardian implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer guardianId;
    private Integer seniorId;
    private String name;
    private String loginId;   // 전화번호 (로그인 아이디로 사용)
    private String loginPw;
    private LocalDateTime createdAt;

    public Guardian() {
    }

    /** 신규 등록용 (guardianId 없음, DB가 자동 생성) */
    public Guardian(Integer seniorId, String name, String loginId, String loginPw) {
        this.seniorId = seniorId;
        this.name = name;
        this.loginId = loginId;
        this.loginPw = loginPw;
    }

    public Integer getGuardianId() {
        return guardianId;
    }

    public void setGuardianId(Integer guardianId) {
        this.guardianId = guardianId;
    }

    public Integer getSeniorId() {
        return seniorId;
    }

    public void setSeniorId(Integer seniorId) {
        this.seniorId = seniorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLoginId() {
        return loginId;
    }

    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public String getLoginPw() {
        return loginPw;
    }

    public void setLoginPw(String loginPw) {
        this.loginPw = loginPw;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** JList 에 표시될 때 이름이 보이도록 */
    @Override
    public String toString() {
        return name;
    }
}
