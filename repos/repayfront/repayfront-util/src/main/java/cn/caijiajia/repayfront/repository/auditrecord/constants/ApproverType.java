package cn.caijiajia.repayfront.repository.auditrecord.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
public enum ApproverType {

    /**
     * applicantType
     */
    SYSTEM("系统"),
    CUSTOMER_SERVICE("客服"),
    ;

    @Getter
    private String caption;

    ApproverType(String caption) {
        this.caption = caption;
    }
}
