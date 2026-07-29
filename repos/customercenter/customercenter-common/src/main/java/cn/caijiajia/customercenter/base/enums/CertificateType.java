package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

/**
 * 证件类型枚举
 *
 * @author 付晓飞
 * @date 2024/5/10 8:52 下午
 */
@Getter
public enum CertificateType {

    // 身份证
    ID_CARD(1, "身份证"),
    // 护照
    PASSPORT(2, "护照"),
    ;

    private final int code;

    /**
     * 描述
     */
    private final String desc;

    CertificateType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据描述获取枚举
     * @param desc 描述
     * @return 枚举,默认返回身份证
     */
    public static CertificateType getByDesc(String desc) {
        for (CertificateType value : CertificateType.values()) {
            if (value.getDesc().equals(desc)) {
                return value;
            }
        }
        return CertificateType.ID_CARD;
    }
}
