package cn.caijiajia.hbloandeal.common.enums;

/**
 * Created by Harry on 2018/2/1.
 */
public enum ThirdRepayStatus {

    CREATED("UNKNOWN"), FAILED("FAILED"), SUCCESS("SUCCESS");

    private String desc;
    ThirdRepayStatus(String desc){
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
