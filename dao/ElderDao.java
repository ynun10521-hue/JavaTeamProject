package dao;

import model.Elder;

import java.util.List;
import java.util.stream.Collectors;

/** 어르신(Elder) 정보 파일 저장/조회 담당 */
public class ElderDao extends GenericFileDAO<Elder> {

    public ElderDao() {
        super("elders.dat");
    }

    @Override
    protected String extractId(Elder item) {
        return item.getElderId();
    }

    /** 소속 시설별 어르신 목록 */
    public List<Elder> findByFacility(String facilityId) {
        return findAll().stream()
                .filter(e -> facilityId.equals(e.getFacilityId()))
                .collect(Collectors.toList());
    }

    /** 활성화된(비활성화 안 된) 어르신만 */
    public List<Elder> findActiveOnly() {
        return findAll().stream()
                .filter(Elder::isActive)
                .collect(Collectors.toList());
    }
}
