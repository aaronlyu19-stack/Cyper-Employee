package cn.caijiajia.user.common.constant;

/**
 * 工单状态
 *
 * @author gaolong
 * @date 2020/2/27
 */
public enum ProcessStatusEnum {

    /**
     * 通过
     */
    STATUS_APPROVED,
    /**
     * 踢退
     */
    STATUS_REJECTED,
    /**
     * 审核中
     */
    STATUS_APPROVING,
    /**
     * 过期
     */
    STATUS_EXPIRED
}
