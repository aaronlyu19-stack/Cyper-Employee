package cn.caijiajia.channelcore.dal.mybatis.model;

import java.util.Date;

public class SensitiveCusMob {
    private Long id;

    private String uid;

    private String contactName;

    private String mobMd5;

    private String mobSha;

    private String keyWord;

    private Date createdAt;

    private Date updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getMobMd5() {
        return mobMd5;
    }

    public void setMobMd5(String mobMd5) {
        this.mobMd5 = mobMd5;
    }

    public String getMobSha() {
        return mobSha;
    }

    public void setMobSha(String mobSha) {
        this.mobSha = mobSha;
    }

    public String getKeyWord() {
        return keyWord;
    }

    public void setKeyWord(String keyWord) {
        this.keyWord = keyWord;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}