package cn.caijiajia.channelcore.difference.tckj.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 审核状态
 * 109审批通过；
 * 108 授信审核中；
 * 110=审批不通过；
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum CreditAuditStatus {
    /**
     * 审批通过
     */
    ALLOW(109,"审批通过"),
    /**
     * 授信审核中
     */
    PROCESSING(108,"授信审核中"),
    /**
     * 审批不通过
     */
    REJECT(110,"审批不通过"),
    /**
     * 订单关闭
     */
    CLOSE(404,"订单关闭"),;
    private final Integer code;
    private final String msg;
}
