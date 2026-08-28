package service;
 
import dao.ElderDao;
import model.Elder;
 
import java.util.List;
 
/**
 * 회원(어르신) 관련 비즈니스 로직. S-00 프로필 선택, S-03 회원 관리 화면에서 사용.
 * DB의 user_senior 테이블을 조회/등록/수정함.
 */
public class MemberService {
 
    private final ElderDao elderDao = new ElderDao();
 
    public List<Elder> getActiveMembers(int adminId) {
        return elderDao.findByAdmin(adminId).stream()
                .filter(Elder::isActive)
                .toList();
    }
 
    //회원 삭제 메서드
    public void deleteMember(int seniorId) {
        elderDao.delete(seniorId);
    }
    
    public List<Elder> getInactiveMembers(int adminId) {
        return elderDao.findByAdmin(adminId).stream()
                .filter(e -> !e.isActive())
                .toList();
    }
 
    public List<Elder> searchByKeyword(int adminId, String keyword) {
        String kw = (keyword == null) ? "" : keyword.trim();
        List<Elder> all = elderDao.findByAdmin(adminId);
        if (kw.isEmpty()) {
            return all;
        }
        return all.stream()
                .filter(e -> (e.getName() != null && e.getName().contains(kw))
                        || (e.getNickname() != null && e.getNickname().contains(kw)))
                .toList();
    }
 
    public List<Elder> filterByInitial(int adminId, String chosung) {
        return elderDao.findByAdmin(adminId).stream()
                .filter(e -> e.getInitialConsonant().equals(chosung))
                .toList();
    }
 
    /** 새 회원 등록 */
    public void register(Elder elder) {
        elderDao.save(elder);
    }
 
    public void updateInfo(Elder elder) {
        elderDao.update(elder);
    }
 
    /** 완전 삭제 대신 비활성화 처리 (데이터 이력 보존) */
    public void deactivate(int seniorId) {
        elderDao.findById(seniorId).ifPresent(e -> {
            e.setActive(false);
            elderDao.update(e);
        });
    }

}
 
