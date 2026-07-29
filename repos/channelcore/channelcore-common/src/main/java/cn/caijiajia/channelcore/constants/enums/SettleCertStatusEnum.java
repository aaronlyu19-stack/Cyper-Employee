package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 结清证明状态
 *
 * @author liuchenglong
 * @date 2025-09-02 17:08
 */
@Getter
@AllArgsConstructor
public enum SettleCertStatusEnum {

    /**
     * ISSUING:开具中
     * ISSUED:已开具
     */
    ISSUING("开具中"),
    ISSUED("已开具");


    /**
     * 描述
     */
    private final String desc;

    /**
     * 通过name获取枚举
     *
     * @param name 枚举名
     * @return 枚举
     */
    public static SettleCertStatusEnum getByName(String name) {
        for (SettleCertStatusEnum value : values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
