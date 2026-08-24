package dao;
 
import model.Elder;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
 
// 어르신(user_senior 테이블) DB 조회/등록/수정 담당
public class ElderDao {
 
    public List<Elder> findByAdmin(int adminId) {
        String sql = "SELECT * FROM user_senior WHERE admin_id = ? ORDER BY senior_id";
        List<Elder> result = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, adminId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ElderDao] findByAdmin 실패: " + e.getMessage());
        }
        return result;
    }
 
    public Optional<Elder> findById(int seniorId) {
        String sql = "SELECT * FROM user_senior WHERE senior_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, seniorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ElderDao] findById 실패: " + e.getMessage());
        }
        return Optional.empty();
    }
 
    // 새 어르신 등록. 성공하면 DB가 생성한 senior_id를 elder 객체에 채워넣음
    public void save(Elder elder) {
        String sql = "INSERT INTO user_senior (admin_id, name, birth_date, gender, nickname, profile_avatar, is_active, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, elder.getAdminId());
            pstmt.setString(2, elder.getName());
            if (elder.getBirthDate() != null) {
                pstmt.setDate(3, Date.valueOf(elder.getBirthDate()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }
            pstmt.setString(4, elder.getGender());
            pstmt.setString(5, elder.getNickname());
            pstmt.setString(6, elder.getProfileAvatar());
            pstmt.setBoolean(7, elder.isActive());
            pstmt.executeUpdate();
 
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    elder.setSeniorId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ElderDao] save 실패: " + e.getMessage());
        }
    }
 
    public void update(Elder elder) {
        String sql = "UPDATE user_senior SET name=?, birth_date=?, gender=?, nickname=?, profile_avatar=?, is_active=? "
                + "WHERE senior_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, elder.getName());
            if (elder.getBirthDate() != null) {
                pstmt.setDate(2, Date.valueOf(elder.getBirthDate()));
            } else {
                pstmt.setNull(2, Types.DATE);
            }
            pstmt.setString(3, elder.getGender());
            pstmt.setString(4, elder.getNickname());
            pstmt.setString(5, elder.getProfileAvatar());
            pstmt.setBoolean(6, elder.isActive());
            pstmt.setInt(7, elder.getSeniorId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ElderDao] update 실패: " + e.getMessage());
        }
    }
    
    public void delete(int seniorId) {
        String sql = "DELETE FROM user_senior WHERE senior_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, seniorId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("[ElderDao] DB 회원 삭제 완료! (ID: " + seniorId + ")");
            }

        } catch (SQLException e) {
            System.err.println("[ElderDao] DB 회원 삭제 실패: " + e.getMessage());
        }
    }
    
    private Elder mapRow(ResultSet rs) throws SQLException {
        Elder e = new Elder();
        e.setSeniorId(rs.getInt("senior_id"));
        e.setAdminId(rs.getInt("admin_id"));
        e.setName(rs.getString("name"));
        Date birth = rs.getDate("birth_date");
        e.setBirthDate(birth != null ? birth.toLocalDate() : null);
        e.setGender(rs.getString("gender"));
        e.setNickname(rs.getString("nickname"));
        e.setProfileAvatar(rs.getString("profile_avatar"));
        e.setActive(rs.getBoolean("is_active"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            e.setCreatedAt(created.toLocalDateTime());
        }
        return e;
    }
}
