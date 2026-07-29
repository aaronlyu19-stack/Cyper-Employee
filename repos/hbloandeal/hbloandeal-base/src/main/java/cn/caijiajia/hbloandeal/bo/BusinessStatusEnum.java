package cn.caijiajia.hbloandeal.bo;

/**
 * @author shehong
 * @date 2019/2/18
 */
public enum  BusinessStatusEnum {
    APP_ACCEPT_H5_ACCEPT("APP端开通，H5端开通"),
    APP_ACCEPT_H5_NOT_ACCEPT("APP端开通，H5端未开通"),
    APP_NOT_ACCEPT("APP端未开通");


    private String description;

    BusinessStatusEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
