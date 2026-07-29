package cn.caijiajia.channelcore.difference.tcfq.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 9:58
 */
@Getter
@AllArgsConstructor
public enum LendStatusEnum {
    SUCCESS(0, "放款成功"),
    FAIL(1, "放款失败"),
    PROCESSING(2, "放款中"),
    SUPPLEMENTS(3, "放款到存管账户（待二次提现）"),
    ;
    private Integer code;
    private String desc;
}
