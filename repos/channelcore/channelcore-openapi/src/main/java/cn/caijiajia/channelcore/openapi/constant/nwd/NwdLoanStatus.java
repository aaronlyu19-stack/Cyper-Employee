
package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 首复贷标签
 * 0：首贷
 * 1：复贷
 */
@Getter
@AllArgsConstructor
public enum NwdLoanStatus {
    /**
     * 首贷
     */
    FIRST_LOAN(0, "首贷"),
    /**
     * 复贷
     */
    OLD_LOAN(1, "复贷");
    private final Integer code;
    private final String msg;
}
