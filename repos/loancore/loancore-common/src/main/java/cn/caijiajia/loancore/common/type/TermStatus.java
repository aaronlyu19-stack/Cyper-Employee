package cn.caijiajia.loancore.common.type;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 期供状态
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum TermStatus {

    /**
     * 未到期 Undue
     */
    U(false, false, false),
    /**
     * 未到期还款
     */
    X(false, true, false),
    /**
     * 已逾期 Overdue
     */
    O(true, true, false),
    /**
     * 已退汇 Redeem
     */
    R(false, true, true),
    /**
     * 已还款 Settle
     */
    S(false, true, true),
    /**
     * 退货结清
     */
    A(false, true, true);

    /**
     * 是否逾期
     */
    private final boolean overdue;
    /**
     * 是否出账
     */
    private final boolean isXfr;
    /**
     * 是否终态
     */
    private final boolean end;

    public static final List<TermStatus> LEND_STATUS_LIST = Lists.newArrayList(TermStatus.U,TermStatus.X,TermStatus.O);

}
