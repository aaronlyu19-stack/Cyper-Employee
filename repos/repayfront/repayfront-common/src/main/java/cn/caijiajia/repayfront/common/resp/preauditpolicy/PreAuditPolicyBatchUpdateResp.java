package cn.caijiajia.repayfront.common.resp.preauditpolicy;

import lombok.*;

/**
 * 预审规则批量更新响应
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreAuditPolicyBatchUpdateResp {

    /**
     * 是否成功（全部成功则为 true，任一失败则为 false）
     */
    private Boolean success;

    /**
     * 结果消息
     */
    private String message;
}