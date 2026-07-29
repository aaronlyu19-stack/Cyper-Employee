package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款状态
 */
@Getter
@AllArgsConstructor
public enum HtjrRepayStatusEnum {

    REPAYING("还款中"),
    FAIL("还款失败"),
    SUCCESS("还款成功"),
    PART("部分成功"),
    ;

    private String desc;
}


