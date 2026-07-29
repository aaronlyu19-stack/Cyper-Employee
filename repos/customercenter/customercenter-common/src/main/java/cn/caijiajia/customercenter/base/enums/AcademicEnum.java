package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 学历枚举
 * 
 * @author 付晓飞
 * @date 2024/7/16 上午10:57
 */
@Getter
public enum AcademicEnum {

    // 学历
    DOCTOR("博士", 8),
    MASTER("硕士", 7),
    BACHELOR("本科", 6),
    POST_SECONDARY("大专", 5),
    HIGH("高中", 4),
    SECONDARY("中专", 3),
    JUNIOR_HIGH("初中", 2),
    ELEMENTARY("小学", 1),
    OTHER("其他", 0),
    ;

    AcademicEnum(String desc, int level) {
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
    public boolean compareLevel(AcademicEnum other) {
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
    public static AcademicEnum getByDesc(String desc) {
        AcademicEnum[] values = values();
        for (AcademicEnum value : values) {
            if (StringUtils.equals(desc, value.desc)) {
                return value;
            }
        }
        return null;
    }
}
