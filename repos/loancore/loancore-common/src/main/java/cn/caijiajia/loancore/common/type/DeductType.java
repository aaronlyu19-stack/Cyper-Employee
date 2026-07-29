package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款类型
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum DeductType {
    MANUAL_REPAY("主动还款"),
    OFFLINE_REPAY("线下还款"),
    COMPENSATION_REPAY("代偿还款"),
    BUYBACK_REPAY("回购还款"),
    ;

    private final String desc;

    public OrderType convertToOrderType(){
        return OrderType.valueOf(this.name());
    }

}

