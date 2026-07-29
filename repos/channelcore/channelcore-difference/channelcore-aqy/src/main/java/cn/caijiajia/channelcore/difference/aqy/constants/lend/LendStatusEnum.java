package cn.caijiajia.channelcore.difference.aqy.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/02/07
 */
@Getter
@AllArgsConstructor
public enum LendStatusEnum {

    /**
     * 放款成功
     */
    SUCCESS(0, "放款成功"),
    /**
     * 放款失败
     */
    FAIL(1, "放款失败"),
    /**
     * 放款中
     */
    PROCESSING(2, "放款中"),
    /**
     * 放款到存管账户
     */
    SUPPLEMENTS(3, "放款到存管账户（待二次提现）"),
    ;
    private final Integer code;
    private final String desc;
}
