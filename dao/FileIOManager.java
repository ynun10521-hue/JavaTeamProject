package dao;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 리스트 단위 직렬화 저장/읽기를 담당하는 유틸리티.
 * DB 없이 파일(.dat)로 데이터를 영속화하는 방식(클래스설계서 2.2 IO/DAO 계층)에 대응.
 */
public final class FileIOManager {

    private static final String DATA_DIR = "data";

    private FileIOManager() {
    }

    /** 리스트를 통째로 직렬화해서 파일에 저장 (덮어쓰기) */
    public static <T> void writeObjectList(String fileName, List<T> list) {
        Path path = resolvePath(fileName);
        try {
            Files.createDirectories(path.getParent());
            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(path)))) {
                oos.writeObject(list);
            }
        } catch (IOException e) {
            System.err.println("[FileIOManager] 저장 실패(" + fileName + "): " + e.getMessage());
        }
    }

    /** 파일에서 리스트를 읽어옴. 파일이 없으면 빈 리스트 반환 */
    @SuppressWarnings("unchecked")
    public static <T> List<T> readObjectList(String fileName) {
        Path path = resolvePath(fileName);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(path)))) {
            Object obj = ois.readObject();
            return (List<T>) obj;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[FileIOManager] 읽기 실패(" + fileName + "): " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static Path resolvePath(String fileName) {
        return Path.of(DATA_DIR, fileName);
    }
}
