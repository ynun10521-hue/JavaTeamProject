package dao;

import model.Admin;
import java.sql.*;
import java.util.Optional;

public class AdminDao {

    /**
     * 관리자 ID(admin_id)로 관리자 정보를 조회합니다.
     */
    public Optional<Admin> findById(int adminId) {
        String sql = "SELECT admin_id, admin_name, facility_name, login_id, login_pw, created_at FROM user_admin WHERE admin_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, adminId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Admin admin = new Admin();
                    admin.setAdminId(rs.getInt("admin_id"));
                    admin.setAdminName(rs.getString("admin_name"));
                    admin.setFacilityName(rs.getString("facility_name"));
                    admin.setLoginId(rs.getString("login_id"));
                    admin.setLoginPw(rs.getString("login_pw"));
                    admin.setCreatedAt(rs.getTimestamp("created_at"));
                    return Optional.of(admin);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] AdminDao findById 실패: " + e.getMessage());
        }
        return Optional.empty();
    }
}