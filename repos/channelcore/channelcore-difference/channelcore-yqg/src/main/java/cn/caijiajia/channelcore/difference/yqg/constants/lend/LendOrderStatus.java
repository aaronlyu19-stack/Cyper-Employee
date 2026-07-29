package cn.caijiajia.channelcore.difference.yqg.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2023/5/26 15:58
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum LendOrderStatus {
    LEND_FAIL(45,"借款失败"),
    LENDING(50,"待放款"),
    LOAN_FAIL(69,"放款失败"),
    LEND_SUCCESS(70,"放款成功"),
    PAY_OFF(100,"贷款结清"),
    LEND_CANCEL(199,"贷款取消"),
    ;

    private Integer code;
    private String desc;
}
