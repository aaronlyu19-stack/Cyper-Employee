package cn.caijiajia.channelcore.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 协议权益模式枚举
 *
 * @author liuchenglong
 * @date 2025-07-29 09:52
 */
@Getter
@AllArgsConstructor
public enum ContractEquityModel {

    /**
     * 有权益
     */
    HAS_EQUITY("HAS_EQUITY", "有权益"),

    /**
     * 无权益
     */
    NO_EQUITY("NO_EQUITY", "无权益");

    /**
     * 权益模式编码
     */
    private final String code;

    /**
     * 权益模式描述
     */
    private final String desc;

    /**
     * 通过名称获取编码
     *
     * @param name 名称
     * @return 编码
     */
    public static String getCodeByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (ContractEquityModel value : ContractEquityModel.values()) {
            if (value.name().equals(name)) {
                return value.code;
            }
        }
        return null;
    }
}
