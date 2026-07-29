package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 子借据
 * @author zfl
 * @date 2025/5/13 14:12
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubLoanDO extends BaseDO{
    /**
     * 借据编号
     */
    private String subBillNo;
    /**
     * 主借据编号
     */
    private String mainBillNo;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借据总期数
     */
    private Integer loanTerm;
    /**
     * 借据本金
     */
    private Integer loanPrin;
    /**
     * 借据状态
     */
    private LoanStatus loanStatus;
    /**
     * 结清时间
     */
    private LocalDateTime paidOutTime;
    /**
     * 主担保标识
     */
    private String mainGuaranteeCompany;
    /**
     * 担保公司
     */
    private String guaranteeCompanyCode;
    /**
     * 担保比例
     */
    private BigDecimal guaranteeRate;
    /**
     * 是否再担保
     */
    private String againGuarantee;
    /**
     * 再担保公司
     */
    private String againGuaranteeCompany;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 资金方利率
     */
    private BigDecimal fundCostIntRate;
    /**
     * 联合贷比例
     */
    private BigDecimal contributionRatio;
    /**
     * 是否为兜底方
     * Y:是
     * N:否
     */
    private Indicator backUp;
    /**
     * 借据类型： - 常规订单 - 联合贷主订单 - 联合贷子订单
     */
    private LoanTypeEnum loanType;

    /**
     * 计提精度差
     */
    private BigDecimal acctingAccuracyAmt;
}
