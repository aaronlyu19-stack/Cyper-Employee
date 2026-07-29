package cn.caijiajia.lendengine.lendapply.bizflow.dto.output;

import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import lombok.*;

import java.math.BigDecimal;

/**
 * @author limingliang
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendApplyCommitOutput extends LendengineBaseResp implements ICommonLendApplyOutputStatusSetter {

    /**
     * 订单编号
     */
    private String stageOrderNo;

    /**
     * 借款申请状态
     */
    private LendApplyStatus applyStatus;

    /**
     * 借款申请状态描述
     */
    private String applyStatusDesc;

    /**
     * 放款记录状态
     */
    private LendStatus recordStatus;

    /**
     * 放款记录状态描述
     */
    private String recordStatusDesc;

    /**
     * 风控审核原始结果
     */
    private LoanAuditStatusEnum loanAuditStatusEnum;

    private LendResultType lendResultType;

    private String lendCardId;

    private BigDecimal annualFeeRate;
    private BigDecimal actualAnnualFeeRate;

    /**
     * 风控审核拒绝原因
     */
    private String refuseReason;

    /**
     * 申请借款金额
     * 借款使用交易满减券时，该字段必有值
     */
    private Integer applyLendAmount;

    /**
     * 真实借款金额
     * 借款使用交易满减券时，该字段必有值
     */
    private Integer realLendAmount;
}

