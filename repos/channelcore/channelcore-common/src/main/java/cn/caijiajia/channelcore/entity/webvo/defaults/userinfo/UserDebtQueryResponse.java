package cn.caijiajia.channelcore.entity.webvo.defaults.userinfo;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户欠款查询
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDebtQueryResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 1446202345315024787L;

    /**
     * 总应还金额
     */
    private Integer amount = 0;

    /**
     * 所有未结清计划待还金额
     */
    private Integer totalLeftAmount;

    /**
     * 总待还金额
     */
    private Integer leftAmount = 0;
    /**
     * 待还总本金
     */
    private Integer leftPrincipal = 0;
    /**
     * 待还利息
     */
    private Integer leftFee = 0;
    /**
     * 待还罚息
     */
    private Integer leftInterest = 0;
    /**
     * 待还滞纳金
     */
    private Integer leftLateFee = 0;
    /**
     * 待还担保费
     */
    private Integer leftWarrantyFee = 0;
    /**
     * 待还提前结清手续费
     */
    private Integer leftPrepaymentFee = 0;
    /**
     * 最近还款日
     * 由逾期取最早逾期日期
     * 无逾期取最近应还日
     */
    private Date repayDate;
    /**
     * 最大逾期天数
     */
    private Integer overDueDays = 0;

}
