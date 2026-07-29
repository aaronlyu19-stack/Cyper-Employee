package cn.caijiajia.payment.common.enums.mgr.account;

import lombok.Getter;

/**
 * 转换规则
 */
@Getter
public enum ConverRuleEnum {
    FILE_FIELD("FILE_FIELD", "读取已经存在字段"),
    FILE_NAME("FILE_NAME", "文件名称"),
    RANDOM_INCREMENT("RANDOM_INCREMENT", "随机自增"),
    CUSTOM("CUSTOM", "自定义"),
    FIX_VALUE("FIX_VALUE", "固定值"),
    ;

    private String code;
    private String desc;

    ConverRuleEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
