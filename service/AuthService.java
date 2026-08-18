package service;
 
/**
 * 관리자 로그인 검증 서비스.
 * 클래스설계서 상 "AuthService.loginAdmin() → S-01 로그인 예외 처리(ID/PW/시설번호 불일치)"에 대응.
 *
 * 아직 DB/파일(FacilityDao) 연동 전이라, 관리자 계정을 임시로 하드코딩해뒀음.
 * 나중에 FacilityDao가 만들어지면 ADMIN_ID/ADMIN_PW/FACILITY_NO 상수 대신
 * facilityDao.findByFacilityNo(facilityNo) 같은 조회로 교체하면 됨.
 */
public class AuthService {
 
    private static final String ADMIN_ID = "admin";
    private static final String ADMIN_PW = "1234";
    private static final String FACILITY_NO = "1001";
 
    /** 로그인 실패 사유를 구분해서 알려주기 위한 전용 예외 */
    public static class LoginException extends Exception {
        public LoginException(String message) {
            super(message);
        }
    }
 
    /**
     * 관리자 로그인 검증.
     * 성공하면 그냥 정상 반환하고, 실패하면 사유가 담긴 LoginException을 던짐.
     */
    public void loginAdmin(String id, String pw, String facilityNo) throws LoginException {
        if (id == null || id.isBlank()) {
            throw new LoginException("ID를 입력해주세요.");
        }
        if (pw == null || pw.isBlank()) {
            throw new LoginException("비밀번호를 입력해주세요.");
        }
        if (facilityNo == null || facilityNo.isBlank()) {
            throw new LoginException("시설번호를 입력해주세요.");
        }
 
        if (!id.equals(ADMIN_ID)) {
            throw new LoginException("존재하지 않는 ID입니다.");
        }
        if (!pw.equals(ADMIN_PW)) {
            throw new LoginException("비밀번호가 일치하지 않습니다.");
        }
        if (!facilityNo.equals(FACILITY_NO)) {
            throw new LoginException("등록되지 않은 시설번호입니다.");
        }
        // 여기까지 왔으면 로그인 성공 (예외 없이 정상 종료)
    }
}
 
