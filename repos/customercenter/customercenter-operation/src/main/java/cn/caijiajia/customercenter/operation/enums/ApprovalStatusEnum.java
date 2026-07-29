package cn.caijiajia.customercenter.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：审批状态类型
 *
 * @author 刘豪
 * @date 2024/5/2 10:06
 */
@AllArgsConstructor
@Getter
public enum ApprovalStatusEnum {
    /**
     * 审批状态类型
     */
    PENDING("待审批"),
    APPROVED("已通过"),
    REJECTED("已拒绝"),
    CANCELED("已取消");;
    private final String desc;

}
