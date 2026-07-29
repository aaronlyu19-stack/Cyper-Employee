package cn.caijiajia.channelcore.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 协议联合贷模式枚举
 *
 * @author liuchenglong
 * @date 2025-07-29 09:50
 */
@Getter
@AllArgsConstructor
public enum ContractJointModel {
    /**
     * 联合贷
     */
    JOINT("JOINT", "联合贷"),

    /**
     * 非联合贷
     */
    NOT_JOINT("NOT_JOINT", "非联合贷");

    /**
     * 模式编码
     */
    private final String code;

    /**
     * 模式描述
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
        for (ContractJointModel value : ContractJointModel.values()) {
            if (value.name().equals(name)) {
                return value.code;
            }
        }
        return null;
    }
}
