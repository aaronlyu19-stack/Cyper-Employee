package cn.caijiajia.channelcoreapi.constants.settlecert;

/**
 * 结清证明传输类型
 *
 * @author liuchenglong
 * @date 2025-09-01 11:34
 */
public enum SettleCertTransTypeEnum {
    /**
     * SFTP传输
     */
    SFTP,
    ;

    /**
     * 通过name获取枚举
     *
     * @param name 枚举code
     * @return SettleCertTransTypeEnum
     */
    public static SettleCertTransTypeEnum getByName(String name) {
        for (SettleCertTransTypeEnum value : values()) {
            if (value.name().equals(name)) {
                return value;
            }
        }
        return null;
    }
}
