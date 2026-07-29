package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款模式
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRepayMode {
    CURRENT_REPAY("当期还款"),
    OVERDUE_REPAY("逾期还款"),
    ADVANCE_SETTLE("提前结清"),
    ;

    private String desc;

}
