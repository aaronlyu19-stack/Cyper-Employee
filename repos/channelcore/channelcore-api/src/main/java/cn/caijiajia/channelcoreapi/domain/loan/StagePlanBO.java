package cn.caijiajia.channelcoreapi.domain.loan;

import cn.caijiajia.channelcoreapi.constants.loan.PlanStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 分期信息
 *
 * @author: wuqingwu
 * @create: 2025/02/12 10:00
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class StagePlanBO {

    /**
     * 期数
     */
    private Integer stageNo;
    /**
     * 分期号
     */
    private String stagePlanNo;
    /**
     * 分期状态
     */
    private PlanStatus planStatus;
    /**
     * 逾期状态
     */
    private String exceedStatus;
    /**
     * 还款日
     */
    private LocalDate repaymentDate;
    /**
     * 结清时间
     */
    private LocalDateTime paidOutTime;
    /**
     * 逾期天数
     */
    private Integer overdueDays;
    /**
     * 总应还金额，单位为分
     */
    private Integer amount;
    /**
     * 总应还本金，单位为分
     */
    private Integer principal;
    /**
     * 总应还利息，单位为分
     */
    private Integer interest;
    /**
     * 总应还担保费，单位为分
     */
    private Integer guaranteeFee;
    /**
     * 总应还罚息，单位为分
     */
    private Integer pen;
    /**
     * 总应还提前结清手续费，单位为分
     */
    private Integer preFee;
    /**
     * 优惠总金额，单位为分
     */
    private Integer couponAmount;
    /**
     * 优惠本金，单位为分
     */
    private Integer couponPrincipal;
    /**
     * 优惠利息，单位为分
     */
    private Integer couponInterest;
    /**
     * 优惠担保费，单位为分
     */
    private Integer couponGuaranteeFee;
    /**
     * 调减利息，单位为分
     */
    private Integer adjustInterest;
    /**
     * 调减担保费，单位为分
     */
    private Integer adjustGuaranteeFee;
    /**
     * 调减罚息，单位为分
     */
    private Integer adjustPen;
    /**
     * 已还总金额，单位为分
     */
    private Integer paidAmount;
    /**
     * 已还本金，单位为分
     */
    private Integer paidPrincipal;
    /**
     * 已还利息，单位为分
     */
    private Integer paidInterest;
    /**
     * 已还担保费，单位为分
     */
    private Integer paidGuaranteeFee;
    /**
     * 已还罚息，单位为分
     */
    private Integer paidPen;
    /**
     * 已还提前结清手续费，单位为分
     */
    private Integer paidPreFee;
    /**
     * 未还总金额，单位为分
     */
    private Integer unpaidAmount;
    /**
     * 未还本金，单位为分
     */
    private Integer unpaidPrincipal;
    /**
     * 未还利息，单位为分
     */
    private Integer unpaidInterest;
    /**
     * 未还担保费，单位为分
     */
    private Integer unpaidGuaranteeFee;
    /**
     * 未还罚息，单位为分
     */
    private Integer unpaidPen;
    /**
     * 未还提前结清手续费，单位为分
     */
    private Integer unpaidPreFee;
    /**
     * 扣款类型
     */
    private String deductType;
}
