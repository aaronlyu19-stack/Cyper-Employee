package cn.caijiajia.channelcore.difference.fql.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 额度是否暂停使用
 * @author: xiajiyun
 * @createDate: 2023-03-31 2:08 下午
 */
@Getter
@AllArgsConstructor
public enum FqlCreditQuotaStateEnum {

    //0-正常
    //1-暂不可用
    NORMAL(0, "正常"),
    NOT_NORMAL(1, "暂不可用"),
    ;

    private Integer value;

    private String desc;

}
