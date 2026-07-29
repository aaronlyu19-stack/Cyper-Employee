package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：教育枚举
 *
 * @author 夏宇
 * @date 2024/8/5 15:56
 */
@AllArgsConstructor
@Getter
public enum CreditApplyEducationEnum {

    ELEMENTARY("小学"),
    JUNIOR_HIGH("初中"),
    HIGH("高中"),
    SECONDARY("中专"),
    POST_SECONDARY("大专"),
    BACHELOR("本科"),
    MASTER("硕士"),
    OTHER("其他"),
    DOCTOR("博士");


    private String desc;

    public static CreditApplyEducationEnum getByDesc(String desc) {
        for (CreditApplyEducationEnum type : CreditApplyEducationEnum.values()) {
            if (type.getDesc().equals(desc)) {
                return type;
            }
        }
        return null;
    }

}
