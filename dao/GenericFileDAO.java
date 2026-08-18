package dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 공통 CRUD(findAll/save/update/delete)를 구현한 추상 DAO.
 * 각 도메인별 DAO(ElderDao, GameRecordDao 등)는 파일명과 id 추출 방법만 정의하면 됨.
 */
public abstract class GenericFileDAO<T> {

    protected final String filePath;

    protected GenericFileDAO(String filePath) {
        this.filePath = filePath;
    }

    /** 이 타입에서 고유 id를 어떻게 뽑아낼지 (하위 클래스가 구현) */
    protected abstract String extractId(T item);

    public List<T> findAll() {
        return FileIOManager.readObjectList(filePath);
    }

    public Optional<T> findById(String id) {
        for (T item : findAll()) {
            if (extractId(item).equals(id)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    public void save(T item) {
        List<T> all = findAll();
        all.add(item);
        FileIOManager.writeObjectList(filePath, all);
    }

    public void update(T item) {
        List<T> all = findAll();
        String id = extractId(item);
        List<T> updated = new ArrayList<>();
        for (T existing : all) {
            updated.add(extractId(existing).equals(id) ? item : existing);
        }
        FileIOManager.writeObjectList(filePath, updated);
    }

    public void delete(String id) {
        List<T> all = findAll();
        List<T> remaining = new ArrayList<>();
        for (T existing : all) {
            if (!extractId(existing).equals(id)) {
                remaining.add(existing);
            }
        }
        FileIOManager.writeObjectList(filePath, remaining);
    }
}
