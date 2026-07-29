package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 贷中审核类型枚举
 *
 * @author 付晓飞
 * @date 2022/11/21 5:02 下午
 */
@Getter
public enum LoanAuditEnum {

    // 普通模式的风控审核
    NORMAL_MODE_AUDIT("风控审核", "风控审核中", "风控审核通过"),
    // 断直连数禾风控审核
    CUT_LINE_INNER_AUDIT("「风控内审」", "「风控内审」审核中", "「风控内审」审核通过"),
    // 断直连资方风控审核
    CUT_LINE_FUND_AUDIT("「风控外审」", "「风控外审」审核中", "「风控外审」审核通过"),
    // 放款失败后二次风控
    AFTER_LEND_FAILED_AUDIT("「二次风控」", "「二次风控」审核中", "「二次风控」审核通过"),
    ;

    /**
     * 审核名称
     */
    private String auditName;
    /**
     * 审核中描述
     */
    private String auditingDes;
    /**
     * 审核通过描述
     */
    private String auditedDes;

    LoanAuditEnum(String auditName, String auditingDes, String auditedDes) {
        this.auditName = auditName;
        this.auditingDes = auditingDes;
        this.auditedDes = auditedDes;
    }

}
