package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 * 资金借据DO
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanFundDO extends BaseDO {
    /**
     * 机构编号
     */
    private String org;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 外部借据号
     */
    private String outBillNo;
    /**
     * 资方订单号
     */
    private String loanReceiptNo;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 借据总期数
     */
    private Integer loanTerm;
    /**
     * 借据本金
     */
    private Integer loanPrin;
    /**
     * 放款日期（起息日）
     */
    private LocalDate withdrawDate;
    /**
     * 借据状态
     */
    private LoanStatus loanStatus;
    /**
     * 结清日期
     */
    private LocalDateTime paidOutTime;
    /**
     * 担保模式 ：INDEPENDENT（独立担保），UNION（联合担保）
     */
    private GuaranteeModelEnum guaranteeModel;
    /**
     * 担保编码：INDEPENDENT_RE,UNION_RE
     */
    private String guaranteeCode;
    /**
     * 担保公司
     */
    private String guaranteeCompanyCode;
    /**
     * 是否反担保
     */
    private Indicator reverseGuarantee;
    /**
     * 反担保公司
     */
    private String reverseGuaranteeCompany;
    /**
     * 是否再担保
     */
    private Indicator againGuarantee;
    /**
     * 再担保公司
     */
    private String againGuaranteeCompany;
    /**
     * 是否再反担保
     */
    private Indicator againReverseGuarantee;
    /**
     * 再反担保公司
     */
    private String againReverseGuaranteeCompany;
    /**
     * 助贷主体
     */
    private String collaborativeEntity;
    /**
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 真实资金方成本利率
     */
    private BigDecimal realFundCostIntRate;
    /**
     * 贷款用途
     */
    private String purpose;
    /**
     * 是否联合贷款
     */
    private Indicator isJointLoan;
    /**
     * 五级分类
     */
    private String fiveTier;
    /**
     * 自动五级分类
     */
    private String fiveTierAuto;
    /**
     * 人工五级分类
     */
    private String fiveTierManual;
    /**
     * 借款卡id
     */
    private String bankCardId;
    /**
     * 还款方式参数
     */
    private String repayMethodParameterNo;
    /**
     * 账单日参数
     */
    private String stmtRepayDateParameterNo;
    /**
     * 还款日月末参数
     */
    private String mappingRepayDateParameterNo;
    /**
     * 调整还款日参数
     */
    private String adjustRepayDateParameterNo;
    /**
     * 保费参数
     */
    private String guaranteeParameterNo;
    /**
     * 双保费参数
     */
    private String doubleGuaranteeParameterNo;
    /**
     * 罚息参数
     */
    private String penParameterNo;
    /**
     * 利率参数
     */
    private String rateParameterNo;
    /**
     * 灵活还款参数
     */
    private String freeRepayParameterNo;
    /**
     * 逾期状态
     */
    private String overDueStage = OverDueStage.M0.name();
    /**
     * 结清类型
     */
    private PaidOutType paidOutType;
    /**
     * 债转标记
     */
    private String debtTransferLabel;
    /**
     * 债转时间
     */
    private LocalDate debtTransferDate;
    /**
     * 对客定价
     */
    private BigDecimal intRate;
}
