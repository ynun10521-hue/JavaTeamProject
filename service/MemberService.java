package service;

import dao.ElderDao;
import model.Elder;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 회원(어르신) 관련 비즈니스 로직. S-00 프로필 선택, S-03 회원 관리 화면에서 사용.
 */
public class MemberService {

    private final ElderDao elderDao = new ElderDao();

    public List<Elder> getActiveMembers(String facilityId) {
        return elderDao.findByFacility(facilityId).stream()
                .filter(Elder::isActive)
                .collect(Collectors.toList());
    }

    public List<Elder> getInactiveMembers(String facilityId) {
        return elderDao.findByFacility(facilityId).stream()
                .filter(e -> !e.isActive())
                .collect(Collectors.toList());
    }

    public List<Elder> searchByKeyword(String facilityId, String keyword) {
        String kw = (keyword == null) ? "" : keyword.trim();
        if (kw.isEmpty()) {
            return elderDao.findByFacility(facilityId);
        }
        return elderDao.findByFacility(facilityId).stream()
                .filter(e -> e.getName().contains(kw) || e.getNickname().contains(kw))
                .collect(Collectors.toList());
    }

    public List<Elder> filterByInitial(String facilityId, String chosung) {
        return elderDao.findByFacility(facilityId).stream()
                .filter(e -> e.getInitialConsonant().equals(chosung))
                .collect(Collectors.toList());
    }

    /** 새 회원 등록. id가 비어있으면 자동 생성 */
    public void register(Elder elder) {
        if (elder.getElderId() == null || elder.getElderId().isBlank()) {
            elder.setElderId(UUID.randomUUID().toString());
        }
        elderDao.save(elder);
    }

    public void updateInfo(Elder elder) {
        elderDao.update(elder);
    }

    /** 완전 삭제 대신 비활성화 처리 (데이터 이력 보존) */
    public void deactivate(String elderId) {
        elderDao.findById(elderId).ifPresent(e -> {
            e.setActive(false);
            elderDao.update(e);
        });
    }
}
