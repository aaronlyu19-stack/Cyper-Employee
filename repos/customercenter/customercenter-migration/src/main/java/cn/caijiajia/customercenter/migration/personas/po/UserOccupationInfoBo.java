package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;

import java.util.Date;

/**
 * 用户职业信息
 *
 * @author 付晓飞
 * @date 2024/7/20 下午1:57
 */
//@S3Store(keys = {"uid"})
public class UserOccupationInfoBo implements ISynData {

    public UserOccupationInfoBo() {
    }

    public UserOccupationInfoBo(String uid, String occupationCode, String occupationDesc, Date createdAt, Date updatedAt) {
        this.uid = uid;
        this.occupationCode = occupationCode;
        this.occupationDesc = occupationDesc;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private String uid;

    //职业code
    private String occupationCode;

    //职业信息
    private String occupationDesc;

    private Date createdAt;

    private Date updatedAt;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getOccupationCode() {
        return occupationCode;
    }

    public void setOccupationCode(String occupationCode) {
        this.occupationCode = occupationCode;
    }

    public String getOccupationDesc() {
        return occupationDesc;
    }

    public void setOccupationDesc(String occupationDesc) {
        this.occupationDesc = occupationDesc;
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

    @Override
    public Object getId() {
        return uid;
    }
}
