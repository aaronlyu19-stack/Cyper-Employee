package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 是否准入
 * 0：否
 * 1：是
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum DxmLoanAuditStatus {
    AUDITING(1, " 审批中"),
    AUDITED(2, "审批成功"),
    REJECT(3, "审批失败");
    private final Integer code;
    private final String msg;
}
