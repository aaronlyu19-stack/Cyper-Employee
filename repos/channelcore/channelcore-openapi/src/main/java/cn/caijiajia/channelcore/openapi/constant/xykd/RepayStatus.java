package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/15 14:43
 */
@Getter
@AllArgsConstructor
public enum RepayStatus {
    REPAYING("还款中"),
    FAIL("还款失败"),
    SUCCESS("还款成功"),
    PART_PAID("部分已还")
    ;

    private String msg;
}
