package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.enums
 * @BelongsProject: hbloandeal
 * @Description：结清证明开具类型
 * @date 6/27/23 3:53 PM
 * @Version 1.0
 */
public enum SettleCertTypeEnums {

    ORGANIZATION("征信上报机构版"),

    PLATFORM("平台开具版");

    private String desc;

    SettleCertTypeEnums(String desc){
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }}
