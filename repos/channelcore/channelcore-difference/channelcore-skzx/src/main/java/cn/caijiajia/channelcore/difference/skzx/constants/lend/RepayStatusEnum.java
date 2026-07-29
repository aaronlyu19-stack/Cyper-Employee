package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/15 16:59
 */
@Getter
@AllArgsConstructor
public enum RepayStatusEnum {
    SUCCESS("S", "还款成功"),
    FAIL("F", "还款失败"),
    PROCESSING("P", "处理中"),
    WAIT("W", "等待智信引擎扣款处理"),
    PART_SUCCESS("PS","部分还款成功"),
    ;

    private String code;

    private String desc;
}
