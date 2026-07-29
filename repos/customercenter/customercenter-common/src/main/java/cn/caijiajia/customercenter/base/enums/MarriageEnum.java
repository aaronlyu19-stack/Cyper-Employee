package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 婚姻状态枚举
 *
 * @author 付晓飞
 * @date 2025/8/5 16:25
 */
@Getter
public enum MarriageEnum {

    UNMARRIED("未婚", "未婚"),
    MARRIED("已婚", "已婚"),
    OTHER("其他", "其他"),
    ;

    MarriageEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 编码
     */
    private final String code;

    /**
     * 描述
     */
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举
     */
    public static MarriageEnum getByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        for (MarriageEnum value : MarriageEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return OTHER;
    }
}
