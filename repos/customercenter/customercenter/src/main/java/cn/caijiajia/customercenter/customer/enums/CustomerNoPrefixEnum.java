package cn.caijiajia.customercenter.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：客户号前缀
 *
 * @author 刘豪
 * @date 2024/12/5 10:57
 */

@Getter
@AllArgsConstructor
public enum CustomerNoPrefixEnum {
    ZHX("ZHX", "zhxcustomercenter"),
    XD("XD", "xdcustomercenter"),
    HB(null, "customercenter");
    private final String code;
    private final String applicationName;

    /**
     * 根据系统名称获取code
     * @param applicationName 系统名称
     * @return 前缀
     */
    public static String getCode(String applicationName) {
        for (CustomerNoPrefixEnum value : CustomerNoPrefixEnum.values()) {
            if (value.getApplicationName().equals(applicationName)) {
                return value.getCode();
            }
        }
        return null;
    }
}
