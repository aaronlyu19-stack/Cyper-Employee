package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 主体类型
 */
@Getter
public enum EntityTypeEnum {
    /**
     * 主体编码
     */
    SH("数禾"),
    XD("小贷"),
    ;

    /**
     * 主体描述
     */
    private String desc;

    EntityTypeEnum(String desc) {
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 枚举code
     * @return 枚举
     */
    public static EntityTypeEnum getByCode(String code) {
        for (EntityTypeEnum value : EntityTypeEnum.values()) {
            if (value.name().equals(code)) {
                return value;
            }
        }
        return SH;
    }

}
