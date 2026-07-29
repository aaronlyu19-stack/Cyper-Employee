package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/13 5:45 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanRepayCalcBO {

    /**
     * 还款模式
     */
    private RepaySceneEnum repaySceneEnum;

    /**
     * 订单基本信息
     */
    private LoanDO loanDO;

    /**
     * 分期基本信息(全部分期)
     */
    private List<TermDO> origTermDOs;

    /**
     * 本次还款分期信息
     */
    private List<CalcRepayTermBO> repayTermBOS;

    /**
     * 还款日期
     */
    private LocalDate repayDate;

    /**
     *
     */
    private RepayConfig repayConfig;


    /**
     * 是否灵活还款
     */
    private Indicator freeRepay;

}
