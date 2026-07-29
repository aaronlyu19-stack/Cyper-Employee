package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 凭证类型枚举
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@AllArgsConstructor
public enum CertificateTypeEnum {

    /**
     * 放款凭证
     */
    LOAN("LOAN", "放款凭证"),

    /**
     * 代偿凭证
     */
    COMPENSATION("COMPENSATION", "代偿凭证"),
    /**
     * 回购凭证
     */
    BUY_BACK("BUYBACK", "回购凭证")
    ;

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型描述
     */
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举
     */
    public static CertificateTypeEnum getByCode(String code) {
        for (CertificateTypeEnum typeEnum : CertificateTypeEnum.values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }

    /**
     * 校验编码是否有效
     *
     * @param code 编码
     * @return 是否有效
     */
    public static boolean isValid(String code) {
        return getByCode(code) != null;
    }
}
