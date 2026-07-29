package cn.caijiajia.loancore.common.type;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 贷款状态
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum LoanStatus {

    /**
     * 正常 Normal
	 * 未到期
     */
    N(false, false),
    /**
     * 已逾期 Overdue
     */
    O(true, false),
    /**
     * 已核销 Write off
     */
    W(true, false),
    /**
     * 已结清 Settle
     */
    S(false, true),
    /**
     * 撤单退汇
     */
    R(false, true),
    /**
     * 补息退汇
     */
    I(false, true),
    /**
     * 资金已出让
     */
    E(true, true),
    /**
     * 退货结清
     */
    A(true, true);

    /**
     * 是否逾期
     */
    private final boolean isOverDue;
    /**
     * 是否终态
     */
    private final boolean isEnd;

    /**
     * 在贷订单状态列表
     * @return
     */
    public static List<LoanStatus> getLendingStatusList(){
        return Lists.newArrayList(N,O);
    }

    /**
     * 逾期订单状态列表
     * @return
     */
    public static List<LoanStatus> getOverdueStatusList(){
        return Lists.newArrayList(O);
    }


    /**
     * 借据状态枚举值转换
     * @param indicator
     * @return
     */
    public static LoanStatus valueFrom(String indicator) {
        if (StringUtils.isEmpty(indicator)) {
            return null;
        }
        return LoanStatus.valueOf(indicator);
    }

}
