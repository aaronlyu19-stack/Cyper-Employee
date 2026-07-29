package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.DeductType;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 还款业务参数对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Getter
@Setter
@ToString
public class RepayBO {
    /**
     * 接口类型
     */
    private RepayInterfaceType interfaceType;
    /**
     * 变更事件
     */
    private LoanEventEnum loanEventEnum;
    /**
     * 是否代偿入账
     */
    private Indicator compensate = Indicator.N;
    /**
     * Y：试算 N：入账
     */
    private Indicator trial;
    /**
     * 是否应结
     */
    private Indicator schdActual;
    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 还款日期
     */
    private LocalDate repayDay;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 用户指定了金额
     */
    private Indicator inputAmount;
    /**
     * 还款类型
     */
    private DeductType deductType;
    /**
     * 提交的订单分期信息
     */
    private List<RepayLoanBO> repayLoanList;
    /**
     * 扣款单
     */
    private List<RepayDeductBO> repayDeductList;

    /**
     * 回灌的还款时间
     */
    private Date rechargeRepayTime;

    /**
     * 订单接口类型
     */
    public enum RepayInterfaceType{
        TRIAL,
        APPLY,
        INCOME,
        CLEAR;

    }
}
