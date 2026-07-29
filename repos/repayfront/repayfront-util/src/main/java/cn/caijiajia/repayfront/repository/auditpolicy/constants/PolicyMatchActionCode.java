package cn.caijiajia.repayfront.repository.auditpolicy.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum PolicyMatchActionCode {

    /**
     * policyMatchActionCode
     */
    AUTO_PASS("系统自动审核通过"),
    MANUAL_AUDIT("进入人工审核"),
    AUTO_REJECTED("系统自动审核拒绝"),
    ;

    @Getter
    private String caption;

    PolicyMatchActionCode(String caption) {
        this.caption = caption;
    }
}
