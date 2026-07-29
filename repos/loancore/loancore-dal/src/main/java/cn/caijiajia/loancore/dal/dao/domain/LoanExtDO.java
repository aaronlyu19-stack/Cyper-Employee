package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanExtDO extends BaseDO {
    private String uid;
    private String billNo;
    private BigDecimal realAnnualFeeRate;
    private BigDecimal realRateWithoutRebateAmount;
    private BigDecimal realFundRate;
    private Integer orderLimitAmt;
    private BigDecimal orderSettleRate;
    private String fundTag;
    private LoanExtensionInfoDO extension;

}
