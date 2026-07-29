package cn.caijiajia.accountingoperation.constant.adjust;


import lombok.Getter;

/**
 * @description: 调账来源-枚举
 * @author: xiajiyun
 */
@Getter
public enum AdjustTypeEnum {

    SPECIAL_REDUCE("特殊减免"),
    NORMAL_REDUCE("普通减免"),
    CUST_REDUCE("客服调账"),
    ;
    private String value;

    AdjustTypeEnum(String value) {
        this.value = value;
    }

}
