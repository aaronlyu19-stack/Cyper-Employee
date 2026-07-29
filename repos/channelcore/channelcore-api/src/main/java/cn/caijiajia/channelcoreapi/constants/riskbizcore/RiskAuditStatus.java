package cn.caijiajia.channelcoreapi.constants.riskbizcore;

import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 风险审核状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Getter
@AllArgsConstructor
public enum RiskAuditStatus {
    /**
     * 审核中
     */
    AUDIT(AccountAdjustStatus.PROCESSING),
    /**
     * 审核通过
     */
    SUCCESS(AccountAdjustStatus.SUCCESS),
    /**
     * 审核拒绝
     */
    FAILED(AccountAdjustStatus.FAILED)

    ;

    private final AccountAdjustStatus adjustStatus;
}
