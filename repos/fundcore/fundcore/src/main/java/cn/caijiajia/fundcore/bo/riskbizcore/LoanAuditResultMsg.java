package cn.caijiajia.fundcore.bo.riskbizcore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * LE贷中风险审核结果
 *
 * @author 黄士民
 * @date 2024/10/11 16:12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoanAuditResultMsg {

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 对客定价
     */
    private BigDecimal annualFeeRate;

    /**
     * 借款来源
     */
    private String lendSource;

    /**
     * 审核结果
     */
    private String auditResult;

    /**
     * uid
     */
    private String uid;

    /**
     * 流水号
     */
    private String bizSerial;

    /**
     * 借款卡
     */
    private String lendCardNo;

    /**
     * 借款卡手机号
     */
    private String lendCardReservedPhone;

    /**
     * 还款卡
     */
    private String repayCardNo;

    /**
     * 还款卡手机号
     */
    private String repayCardReservedPhone;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 审核时间
     */
    private Date auditTime;

    /**
     * 借款用途
     */
    private String comUseType;

}
