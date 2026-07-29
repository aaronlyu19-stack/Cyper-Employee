package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 学位枚举
 *
 * @author 付晓飞
 * @date 2024/7/2 上午10:02
 */
@Getter
public enum DegreeEnum {

    // 博士|硕士|学士
    DOCTOR("博士", 3),
    MASTER("硕士", 2),
    BACHELOR("学士", 1)
    ;

    DegreeEnum(String desc, int level) {
        this.desc = desc;
        this.level = level;
    }

    /**
     * 描述
     */
    private final String desc;

    /**
     * 级别
     */
    private final int level;

    /**
     * 级别比较
     * @param other     带比较学位枚举
     * @return     比较结果
     */
    public boolean compareLevel(DegreeEnum other) {
        if (other == null) {
            return true;
        }
        return this.level > other.level;
    }

    /**
     * 通过描述获取学位枚举
     * @param desc      描述
     * @return  学位枚举
     */
    public static DegreeEnum getByDesc(String desc) {
        DegreeEnum[] values = values();
        for (DegreeEnum value : values) {
            if (StringUtils.equals(desc, value.desc)) {
                return value;
            }
        }
        return null;
    }

}
