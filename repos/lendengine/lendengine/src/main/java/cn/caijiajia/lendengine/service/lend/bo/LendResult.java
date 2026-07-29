package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.common.constant.VcodeSceneCode;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.loan.common.resp.order.CreateOrderResp;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 12:41
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendResult {
    //是否审核中
    private LendResultType lendResultType;
    //动码发送方
    private VcodeSceneCode vcodeScene = VcodeSceneCode.DEFAULT;
    //
    private CreateOrderResp stageOrder;
    private String assetBank;
    private String assetProductId;
    private String orderNo;
    private String lendCardId;
    private BigDecimal annualFeeRate;
    private BigDecimal actualAnnualFeeRate;
    private LoanAuditStatusEnum loanAuditStatusEnum;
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
