package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.bo.jointloan.SubLoanRepayTrialBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Created by zhanghao on 2019/6/12.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialResp implements IBaseResult {
    /**
     * 是否查询成功
     */
    private StatusEnum status;
    /**
     * 返回码
     */
    private String retCode;

    /**
     * 返回描述
     */
    private String retMsg;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 利息
     */
    private BigDecimal interest;

    /**
     * 本金
     */
    private BigDecimal principal;

    /**
     * 试算金额
     */
    private BigDecimal trialAmount;

    /**
     * 结清额外手续费
     */
    private BigDecimal earlySettleFee;

    /**
     * 提前还款手续费
     */
    private BigDecimal advanceRepayFee;

    /**
     * 轻资产AMC模式资产管理服务费
     */
    private BigDecimal amcServiceFee;

    /**
     * 应还总金额
     */
    private BigDecimal totalAmt;

    /**
     * 复利
     */
    private BigDecimal compoundInterest;

    /**
     * 罚息
     */
    private BigDecimal penaltyInterest;
    /**
     * 保费
     */
    private BigDecimal premium;

    /**
     * 附加参数
     */
    private Map<String, Object> extraParam;

    /**
     * payment扣款金额
     */
    private BigDecimal deductAmount;

    /**
     * payment扣款-分账金额
     */
    private BigDecimal shareAmount;

    /**
     * 联合贷子借据试算信息
     */
    private List<SubLoanRepayTrialBo> jointLoanSubLoanRepayTrialList;

}
