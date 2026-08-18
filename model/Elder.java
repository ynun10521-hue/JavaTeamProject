package model;
 
import java.io.Serializable;
import java.time.LocalDate;
 
/**
 * 어르신(회원) 정보. 클래스설계서의 Member에 대응하되, 팀 저장소 관례에 맞춰 이름은 Elder로 둠.
 * 관리자가 S-03 회원 관리 화면에서 등록/수정하고, S-00 프로필 선택 화면에서 카드로 표시됨.
 */
public class Elder implements Serializable {
 
    private static final long serialVersionUID = 1L;
 
    private String elderId;
    private String facilityId;
    private String name;
    private String nickname;
    private String gender;
    private LocalDate birthDate;
    private String characterIconPath;
    private boolean active = true;
 
    public Elder() {
    }
 
    public Elder(String elderId, String facilityId, String name, String nickname,
                 String gender, LocalDate birthDate, String characterIconPath) {
        this.elderId = elderId;
        this.facilityId = facilityId;
        this.name = name;
        this.nickname = nickname;
        this.gender = gender;
        this.birthDate = birthDate;
        this.characterIconPath = characterIconPath;
        this.active = true;
    }
 
    public String getElderId() {
        return elderId;
    }
 
    public void setElderId(String elderId) {
        this.elderId = elderId;
    }
 
    public String getFacilityId() {
        return facilityId;
    }
 
    public void setFacilityId(String facilityId) {
        this.facilityId = facilityId;
    }
 
    public String getName() {
        return name;
    }
 
    public void setName(String name) {
        this.name = name;
    }
 
    public String getNickname() {
        return nickname;
    }
 
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
 
    public String getGender() {
        return gender;
    }
 
    public void setGender(String gender) {
        this.gender = gender;
    }
 
    public LocalDate getBirthDate() {
        return birthDate;
    }
 
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
 
    public String getCharacterIconPath() {
        return characterIconPath;
    }
 
    public void setCharacterIconPath(String characterIconPath) {
        this.characterIconPath = characterIconPath;
    }
 
    public boolean isActive() {
        return active;
    }
 
    public void setActive(boolean active) {
        this.active = active;
    }
 
    /** 프로필 카드 등에 표시할 이름 (별명이 있으면 별명, 없으면 본명) */
    public String getDisplayName() {
        return (nickname != null && !nickname.isBlank()) ? nickname : name;
    }
 
    /** S-00 초성 검색 버튼에서 사용: 표시 이름의 첫 글자 초성 반환 */
    public String getInitialConsonant() {
        String display = getDisplayName();
        if (display == null || display.isEmpty()) {
            return "";
        }
        char first = display.charAt(0);
        if (first < 0xAC00 || first > 0xD7A3) {
            return String.valueOf(first);
        }
        String[] chosung = {
                "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ",
                "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
        };
        int index = (first - 0xAC00) / (21 * 28);
        return chosung[index];
    }
 
    @Override
    public String toString() {
        return getDisplayName();
    }
}
 
