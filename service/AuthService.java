package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import dao.AdminDao;
import dao.DBUtil;
import model.Admin;

/**
 * 관리자 로그인 검증 서비스. DB의 user_admin 테이블(admin_id, facility_name, login_id,
 * login_pw)로 검증함. 화면에서 입력받는 "시설번호"는 실제로는 user_admin의 PK인 admin_id 값임 (예: 동의대 =
 * admin_id 1, login_id "admin1").
 */
public class AuthService {

	private final AdminDao adminDao = new AdminDao();

	// 로그인 실패 사유를 구분해서 알려주기 위한 전용 예외
	public static class LoginException extends Exception {
		public LoginException(String message) {
			super(message);
		}
	}

	/**
	 * 관리자 로그인 검증. 성공하면 로그인한 관리자의 admin_id를 반환하고, 실패하면 사유가 담긴 LoginException을 던짐.
	 */
	public int loginAdmin(String id, String pw, String facilityNoText) throws LoginException {
		if (id == null || id.isBlank()) {
			throw new LoginException("ID를 입력해주세요.");
		}
		if (pw == null || pw.isBlank()) {
			throw new LoginException("비밀번호를 입력해주세요.");
		}
		if (facilityNoText == null || facilityNoText.isBlank()) {
			throw new LoginException("시설번호를 입력해주세요.");
		}

		int adminIdInput;
		try {
			adminIdInput = Integer.parseInt(facilityNoText.trim());
		} catch (NumberFormatException ex) {
			throw new LoginException("시설번호는 숫자로 입력해주세요.");
		}

		// 데이터베이스의 admin_id와 login_id가 모두 일치하는 관리자를 정확히 조회
		String sql = "SELECT admin_id, login_pw FROM user_admin WHERE admin_id = ? AND login_id = ?";

		try (Connection conn = DBUtil.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, adminIdInput);
			pstmt.setString(2, id);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (!rs.next()) {
					throw new LoginException("입력하신 관리자 번호 또는 ID가 일치하지 않습니다.");
				}

				String dbPw = rs.getString("login_pw");
				if (!pw.equals(dbPw)) {
					throw new LoginException("비밀번호가 일치하지 않습니다.");
				}

				// 정확한 DB상의 admin_id를 반환
				int loggedInAdminId = rs.getInt("admin_id");
                view.SessionContext.getInstance().setAdminId(loggedInAdminId); // 🌟 관리자 시설 번호 저장
                return loggedInAdminId;
				
			}
		} catch (SQLException e) {
			throw new LoginException("DB 연결에 실패했습니다: " + e.getMessage());
		}
	}

	// 1. 아이디 중복 확인
	public boolean checkIdDuplicate(String loginId) {
		String sql = "SELECT COUNT(*) FROM user_admin WHERE login_id = ?";
		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, loginId);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) == 0;
				}
			}
		} catch (Exception e) {
			System.err.println("아이디 중복확인 실패: " + e.getMessage());
		}
		return false;
	}

	// 2. 회원가입 (수정됨: 방금 가입된 시설번호 admin_id를 반환)
	public int signupAdmin(String adminName, String facilityName, String loginId, String loginPw) throws Exception {
		String sql = "INSERT INTO user_admin (admin_name, facility_name, login_id, login_pw, created_at) VALUES (?, ?, ?, ?, NOW())";

		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				// INSERT 직후 자동 생성된 PK(admin_id)를 가져오기 위한 옵션 추가
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql,
						java.sql.Statement.RETURN_GENERATED_KEYS)) {

			pstmt.setString(1, adminName);
			pstmt.setString(2, facilityName);
			pstmt.setString(3, loginId);
			pstmt.setString(4, loginPw);

			pstmt.executeUpdate();

			// 방금 생성된 시설번호를 꺼내서 리턴합니다.
			try (java.sql.ResultSet rs = pstmt.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}
		throw new Exception("회원가입 중 시설번호를 생성하지 못했습니다.");
	}

	public boolean checkFacilityDuplicate(String facilityName) {
		String sql = "SELECT COUNT(*) FROM user_admin WHERE facility_name = ?";
		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, facilityName);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) == 0; // 0이면 중복 없음(true), 1 이상이면 이미 존재함(false)
				}
			}
		} catch (Exception e) {
			System.err.println("기관명 중복확인 실패: " + e.getMessage());
		}
		return false;
	}

	// 사이드바에서 관리자 메뉴 진입 시 (재인증)
	public boolean authAdmin(int adminId, String pw) throws LoginException {
		if (pw == null || pw.isBlank()) {
			throw new LoginException("비밀번호를 입력해주세요.");
		}

		String sql = "SELECT login_pw FROM user_admin WHERE admin_id = ?";

		try (Connection conn = DBUtil.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, adminId);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					String dbPw = rs.getString("login_pw");

					if (!pw.equals(dbPw)) {
						throw new LoginException("비밀번호가 일치하지 않습니다.");
					}
					return true;
				} else {
					throw new LoginException("존재하지 않는 관리자 정보입니다.");
				}
			}
		} catch (SQLException e) {
			throw new LoginException("DB 연결 및 조회에 실패했습니다: " + e.getMessage());
		}
	}

	public String getFacilityName(int adminId) {
		Optional<Admin> adminOpt = adminDao.findById(adminId);
		if (adminOpt.isPresent()) {
			String name = adminOpt.get().getFacilityName();
			return (name != null && !name.trim().isEmpty()) ? name : "관리자";
		}
		return "관리자";
	}

	public String getAdminName(int adminId) {
		return getAdminName(adminId);
	}

	public java.util.Map<String, Object> loginGuardian(String phone, String pw) {
		java.util.Map<String, Object> resultMap = new java.util.HashMap<>();

		// user_guardian과 user_senior를 조인하여 연결된 어르신 ID와 이름, 소속 기관 ID를 가져옵니다.
		String sql = "SELECT ug.guardian_id, us.senior_id, us.name AS senior_name, us.admin_id "
				+ "FROM user_guardian ug " + "JOIN user_senior us ON ug.senior_id = us.senior_id "
				+ "WHERE ug.login_id = ? AND ug.login_pw = ?";

		try (java.sql.Connection conn = dao.DBUtil.getConnection();
				java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, phone);
			pstmt.setString(2, pw);

			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					resultMap.put("role", "GUARDIAN");
					resultMap.put("senior_id", rs.getInt("senior_id"));
					resultMap.put("senior_name", rs.getString("senior_name"));
					resultMap.put("admin_id", rs.getInt("admin_id"));
					view.SessionContext.getInstance().setAdminId(rs.getInt("admin_id"));
					return resultMap; // 로그인 성공 시 정보 반환
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null; // 로그인 실패
	}
	
	// ==========================================
    // 계정 정보 찾기 전용 메서드
    // ==========================================

    // 1. 아이디 찾기
    public String findLoginId(String adminName, int adminId, String facilityName) {
        String sql = "SELECT login_id FROM user_admin WHERE admin_name = ? AND admin_id = ? AND facility_name = ?";
        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adminName);
            pstmt.setInt(2, adminId);
            pstmt.setString(3, facilityName);
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getString("login_id");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // 2. 비밀번호 변경을 위한 본인 확인
    public boolean verifyAdminForPwReset(String adminName, String loginId, int adminId) {
        String sql = "SELECT COUNT(*) FROM user_admin WHERE admin_name = ? AND login_id = ? AND admin_id = ?";
        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adminName);
            pstmt.setString(2, loginId);
            pstmt.setInt(3, adminId);
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // 3. 새 비밀번호로 DB 업데이트
    public boolean updatePassword(String loginId, String newPw) {
        String sql = "UPDATE user_admin SET login_pw = ? WHERE login_id = ?";
        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPw);
            pstmt.setString(2, loginId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // 4. 시설번호 찾기
    public Integer findFacilityNo(String loginId, String loginPw, String facilityName) {
        String sql = "SELECT admin_id FROM user_admin WHERE login_id = ? AND login_pw = ? AND facility_name = ?";
        try (java.sql.Connection conn = dao.DBUtil.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loginId);
            pstmt.setString(2, loginPw);
            pstmt.setString(3, facilityName); 
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("admin_id");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
}