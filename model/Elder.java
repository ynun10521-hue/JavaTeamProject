package model;
 
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
 
/**
 * 어르신(회원) 정보. DB의 user_senior 테이블에 그대로 대응.
 * senior_id(PK), admin_id(FK), name, birth_date, gender, nickname, profile_avatar, is_active, created_at
 */
public class Elder implements Serializable {
 
    private static final long serialVersionUID = 1L;
 
    private Integer seniorId;
    private Integer adminId;
    private String name;
    private LocalDate birthDate;
    private String gender;
    private String nickname;
    private String profileAvatar;
    private boolean active = true;
    private LocalDateTime createdAt;
 
    public Elder() {
    }
 
    public Elder(Integer adminId, String name, LocalDate birthDate, String gender,
                 String nickname, String profileAvatar) {
        this.adminId = adminId;
        this.name = name;
        this.birthDate = birthDate;
        this.gender = gender;
        this.nickname = nickname;
        this.profileAvatar = profileAvatar;
        this.active = true;
    }
 
    public Integer getSeniorId() {
        return seniorId;
    }
 
    public void setSeniorId(Integer seniorId) {
        this.seniorId = seniorId;
    }
 
    public Integer getAdminId() {
        return adminId;
    }
 
    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }
 
    public String getName() {
        return name;
    }
 
    public void setName(String name) {
        this.name = name;
    }
 
    public LocalDate getBirthDate() {
        return birthDate;
    }
 
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
 
    public String getGender() {
        return gender;
    }
 
    public void setGender(String gender) {
        this.gender = gender;
    }
 
    public String getNickname() {
        return nickname;
    }
 
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
 
    public String getProfileAvatar() {
        return profileAvatar;
    }
 
    public void setProfileAvatar(String profileAvatar) {
        this.profileAvatar = profileAvatar;
    }
 
    public boolean isActive() {
        return active;
    }
 
    public void setActive(boolean active) {
        this.active = active;
    }
 
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
 
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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
 
