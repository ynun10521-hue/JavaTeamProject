package service;

import dao.GuardianDao;
import model.Guardian;

import java.util.List;

/**
 * 보호자 관련 비즈니스 로직. 보호자 등록 화면에서 사용.
 * DB의 user_guardian 테이블을 조회/등록/수정/삭제함.
 */
public class GuardianService {

    private final GuardianDao guardianDao = new GuardianDao();

    /** 특정 회원(어르신)의 보호자 목록 조회 */
    public List<Guardian> getGuardiansBySeniorId(int seniorId) {
        return guardianDao.findBySeniorId(seniorId);
    }

    /** 신규 보호자 등록 */
    public void register(Guardian guardian) {
        guardianDao.save(guardian);
    }

    /** 보호자 정보 수정 */
    public void updateInfo(Guardian guardian) {
        guardianDao.update(guardian);
    }

    /** 보호자 삭제 */
    public void deleteGuardian(int guardianId) {
        guardianDao.delete(guardianId);
    }
}
