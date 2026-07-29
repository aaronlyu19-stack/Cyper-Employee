package cn.caijiajia.repayengine.common.msg;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/8/26 14:29
 **/
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class PlanRepayEnhanceDetail {
    public String uid;
    public String orderNo;
    public String stagePlanNo;
    public Integer stage;
    public String bank;
    public String assetId;
    public String accountNo;
    public String orderStatus;
    public String planStatus;
    public String planExceedStatus;
    /** * 分期应还日期*/
    private Date repaymentDate;
    /** 格式：35.99%:35.990000 */
    public BigDecimal annualFeeRate;
    /**
     * 订单所属产品编码
     */
    private String productCd;
    /**
     * 是否支持灵活还款 Y、N
     */
    private String supportAnyRepayInd;
    public BusinessTypeEnum businessType;
    /** 原始金额 */
    public Integer amount;
    /** 原始本金 */
    public Integer principal;
    /** 原始利息 */
    public Integer fee;
    /** 原始保费 */
    public Integer warrantyFee;
    /**
     * 应还资产管理咨询费
     */
    private Integer amcFee;
    /** 原始罚息 */
    public Integer interest;
    /** 原始滞纳金 */
    public Integer lateFee;
    /** 原始复利 */
    public Integer compoundInterest;
    /**原始提前结清手续费*/
    public Integer earlySettleFee;

    /**还款方式*/
    public String deductType;
    /** 本次还款金额 */
    public Integer repaymentAmount;
    /** 本次还款本金 */
    public Integer repaymentPrincipal;
    /** 本次还款利息 */
    public Integer repaymentFee;
    /** 本次还款保费 */
    public Integer repaymentWarrantyFee;
    /** 本次还款资产管理咨询费 */
    public Integer repaymentAmcFee;
    /** 本次还款罚息 */
    public Integer repaymentInterest;
    /** 本次还款滞纳金 */
    public Integer repaymentLateFee;
    /** 本次还款复利 */
    public Integer repaymentCompoundInterest;
    /***本次入账提前结清手续费*/
    public Integer repaymentEarlySettleFee;

    /** 待还总金额 */
    public Integer leftAmount;
    /** 待还本金 */
    public Integer leftPrincipal;
    /** 待还利息 */
    public Integer leftFee;
    /** 待还保费 */
    public Integer leftWarrantyFee;
    /**
     * 剩余待还资产管理咨询费
     */
    public Integer leftAmcFee;
    /** 待还罚息 */
    public Integer leftInterest;
    /** 待还滞纳金 */
    public Integer leftLateFee;
    /** 待还复利 */
    public Integer leftCompoundInterest;
    /***待还提前结清手续费*/
    public Integer leftEarlySettleFee;


}
