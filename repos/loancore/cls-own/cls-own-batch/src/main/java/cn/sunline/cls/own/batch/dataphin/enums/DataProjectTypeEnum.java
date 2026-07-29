package cn.sunline.cls.own.batch.dataphin.enums;


public enum DataProjectTypeEnum {

    /**
     * 萃取项目
     */
    DISTILL("萃取项目"),

    /**
     * 一般类型项目
     */
    GENERAL(" 一般类型项目"),

    /**
     * Quick_Audience项目
     */
    QUICK_AUDIENCE("Quick_Audience项目");

    /**
     * 描述
     */
    private String desc;

    public String getDesc() {
        return desc;
    }

    DataProjectTypeEnum(String desc) {
    }
}
