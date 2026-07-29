package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanDefDO extends BaseDO {
    private String org;
    private String exBizOrderId;
    private String custId;
    private String uid;
    private String loanAcctNo;
    private String billNo;
    private String loanRegId;
    private String productCd;
    private String productSubCd;
    private Integer loanTerm;
    private Integer cycleInterval;
    private Integer withdrawAmt;
    private String repayMethod;
    private RateCycleType intRatePeriod;
    private BigDecimal intRate;
    private PenCalcAmtType penRadix;
    private RateCycleType penRatePeriod;
    private BigDecimal penRate;
    private RateCycleType compRatePeriod;
    private BigDecimal compRate;
    private Indicator isJointLoan;
    private String purpose;
    private BigDecimal riskIntRate;
    private BigDecimal fundCostIntRate;

}
