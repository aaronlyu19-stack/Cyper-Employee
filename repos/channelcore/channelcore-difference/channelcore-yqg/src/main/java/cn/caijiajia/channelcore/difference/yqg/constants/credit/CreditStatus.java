package cn.caijiajia.channelcore.difference.yqg.constants.credit;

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
    ALLOW(1,"审批通过"),
    /**
     * 授信审核中
     */
    PROCESSING(0,"授信审核中"),
    /**
     * 审批不通过
     */
    REJECT(2,"审批不通过");
    private final Integer code;
    private final String msg;
}
