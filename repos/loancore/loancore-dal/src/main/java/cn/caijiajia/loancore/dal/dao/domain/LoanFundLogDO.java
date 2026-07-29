package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.AdjustStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.PaidOutType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 * 对资借据日志对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
public class LoanFundLogDO extends BaseDO {
    /**
     * 客户uid
     */
    private String uid;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 借据变动序列号
     */
    private Integer eventId;
    /**
     * 关联编号
     */
    private String logUnionId;
    /**
     * 外部业务流水号
     */
    private String adjustId;
    /**
     * 借据调整类型
     */
    private LoanEventEnum adjustType;
    /**
     * 流水推送状态
     */
    private AdjustStatus adjustStatus;
    /**
     * 原始借据状态
     */
    private LoanStatus preLoanStatus;
    /**
     * 当前借据状态
     */
    private LoanStatus postLoanStatus;
    /**
     * 资方
     */
    private String bank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 借据还款金额
     */
    private Integer repayAmount;
    /**
     * 还款渠道
     */
    private String channel;
    /**
     * 还款扣款入账流水号
     */
    private String inComeserial;
    /**
     * 交易时间
     */
    private LocalDateTime transDate;
    /**
     * 扩展字段
     */
    private String extInfo;
    /**
     * 变更分期
     */
    private String adjustTerm;

    /**
     * 结清类型
     */
    private PaidOutType paidOutType;
    /**
     * 总期数
     */
    private Integer loanTerm;
    /**
     * 对客定价
     */
    private BigDecimal intRate;
    /**
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 真实资金方成本利率
     */
    private BigDecimal realFundCostIntRate;
    /**
     * 借据本金
     */
    private Integer loanPrin;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 放款日期（起息日）
     */
    private LocalDate withdrawDate;
    /**
     * 原业务流水号
     */
    private String oriBizSerial;
}
