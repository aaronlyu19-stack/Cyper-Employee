package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 审核状态
 0:授信中, 1:授信通过, 2:授信拒绝, 3:授信取消
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum CreditStatus {
    /**
     * 审批通过
     */
    PASS("审批通过"),
    /**
     * 授信审核中
     */
    AUDITING("授信审核中"),
    /**
     * 审批不通过
     */
    REFUSE("审批不通过");
    private final String msg;
}
