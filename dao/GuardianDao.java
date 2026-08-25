package dao;

import model.Guardian;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 보호자(user_guardian 테이블) DB 조회/등록/수정/삭제 담당
public class GuardianDao {

    public List<Guardian> findBySeniorId(int seniorId) {
        String sql = "SELECT * FROM user_guardian WHERE senior_id = ? ORDER BY guardian_id";
        List<Guardian> result = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, seniorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[GuardianDao] findBySeniorId 실패: " + e.getMessage());
        }
        return result;
    }

    // 신규 보호자 등록. 성공하면 DB가 생성한 guardian_id를 guardian 객체에 채워넣음
    public void save(Guardian guardian) {
        String sql = "INSERT INTO user_guardian (senior_id, name, login_id, login_pw, created_at) "
                + "VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, guardian.getSeniorId());
            pstmt.setString(2, guardian.getName());
            pstmt.setString(3, guardian.getLoginId());
            pstmt.setString(4, guardian.getLoginPw());
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    guardian.setGuardianId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("[GuardianDao] save 실패: " + e.getMessage());
        }
    }

    public void update(Guardian guardian) {
        String sql = "UPDATE user_guardian SET name=?, login_id=?, login_pw=? WHERE guardian_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, guardian.getName());
            pstmt.setString(2, guardian.getLoginId());
            pstmt.setString(3, guardian.getLoginPw());
            pstmt.setInt(4, guardian.getGuardianId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[GuardianDao] update 실패: " + e.getMessage());
        }
    }

    public void delete(int guardianId) {
        String sql = "DELETE FROM user_guardian WHERE guardian_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, guardianId);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("[GuardianDao] DB 보호자 삭제 완료! (ID: " + guardianId + ")");
            }
        } catch (SQLException e) {
            System.err.println("[GuardianDao] DB 보호자 삭제 실패: " + e.getMessage());
        }
    }

    private Guardian mapRow(ResultSet rs) throws SQLException {
        Guardian g = new Guardian();
        g.setGuardianId(rs.getInt("guardian_id"));
        g.setSeniorId(rs.getInt("senior_id"));
        g.setName(rs.getString("name"));
        g.setLoginId(rs.getString("login_id"));
        g.setLoginPw(rs.getString("login_pw"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            g.setCreatedAt(created.toLocalDateTime());
        }
        return g;
    }
}
