package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.AdjustStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/**
 * 子借据日志
 * @author zfl
 * @date 2025/5/13 14:12
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubLoanLogDO extends BaseDO{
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
    private String inComeSerial;
    /**
     * 交易时间
     */
    private LocalDate transDate;
    /**
     * 借据类型： - 常规订单 - 联合贷主订单 - 联合贷子订单
     */
    private LoanTypeEnum loanType;
    /**
     * 扩展字段
     */
    private String extInfo;
    /**
     * 变更分期
     */
    private String adjustTerm;
}
