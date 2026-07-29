package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

/**
 * 客户实名状态
 *
 * @author 付晓飞
 * @date 2024/9/24 上午10:09
 */
@Getter
public enum CustomerRealnameStatus {

    /**
     * 未实名
     */
    TO_REALNAME((byte) 0, "待实名"),

    /**
     * 已实名
     */
    REALNAME((byte) 1, "已实名"),

    /**
     * 实名被拒
     */
    REALNAME_REJECTED((byte) 2, "实名被拒"),

    /**
     * 初始化
     */
    INIT((byte) 3, "初始化"),
    ;

    CustomerRealnameStatus(byte code, String dec) {
        this.code = code;
        this.dec = dec;
    }

    /**
     * 编码
     */
    private final byte code;

    /**
     * 描述
     */
    private final String dec;

    /**
     * 根据实名状态编码获取实名状态枚举
     *
     * @param code 实名状态编码
     * @return 实名状态枚举
     */
    public static CustomerRealnameStatus getStatusByCode(byte code) {
        for (CustomerRealnameStatus value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}
