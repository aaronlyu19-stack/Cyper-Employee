package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：审批展示枚举
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum YesOrNoEnum {
    /**
     * 审批展示枚举
     */
    TRUE("true", "是"),
    FALSE("false", "否"),
    ;
    private final String code;
    private final String desc;


    /**
     * 根据code获取描述信息
     *
     * @param code 是否审批通过
     * @return 描述
     */
    public static String getDesc(String code) {
        for (YesOrNoEnum templateCodeAttributeEnum : YesOrNoEnum.values()) {
            if (templateCodeAttributeEnum.getCode().equals(code)) {
                return templateCodeAttributeEnum.getDesc();
            }
        }
        return code;
    }

}
