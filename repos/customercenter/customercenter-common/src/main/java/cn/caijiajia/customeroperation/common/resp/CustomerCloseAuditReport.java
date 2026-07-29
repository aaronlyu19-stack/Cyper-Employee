package cn.caijiajia.customeroperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：客户中心注审核报告
 *
 * @author 刘豪
 * @date 2024/5/24 10:36
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCloseAuditReport {
    /**
     * 注销环节类型
     *
     * @see cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum
     */
    private String stepType;
    /**
     * 注销环节名称
     */
    private String stepName;
    /**
     * 取数数据源url
     */
    @Builder.Default
    private String dataSource = "#机密#";
    /**
     * 客户UID
     */
    private String customerUid;
    /**
     * 审核原因
     */
    private String auditReason;
    /**
     * 注意事项
     */
    private String note;
    /**
     * 审核状态：通过；拒绝(默认)
     */
    @Builder.Default
    private Boolean auditFlag = false;
    /**
     * 跳过审核：可跳过，不可跳过
     */
    @Builder.Default
    private Boolean skipAuditFlag = null;
    /**
     * 是否需要客户确认
     */
    @Builder.Default
    private Boolean needConfirm = false;    // 是否需要客户确认
}
