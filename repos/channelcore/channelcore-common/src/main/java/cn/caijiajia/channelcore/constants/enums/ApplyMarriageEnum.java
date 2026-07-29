package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：婚姻枚举
 *
 * @author 夏宇
 * @date 2024/8/5 15:56
 */
@AllArgsConstructor
@Getter
public enum ApplyMarriageEnum {

    MARRIAGED("已婚"),
    UN_MARRIAGED("未婚"),
    OTHERS("其他");

    private String desc;

    public static ApplyMarriageEnum getByDesc(String desc) {
        for (ApplyMarriageEnum type : ApplyMarriageEnum.values()) {
            if (type.getDesc().equals(desc)) {
                return type;
            }
        }
        return null;
    }


}
