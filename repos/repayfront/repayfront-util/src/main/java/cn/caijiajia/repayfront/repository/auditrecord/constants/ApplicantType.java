package cn.caijiajia.repayfront.repository.auditrecord.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
public enum ApplicantType {

    /**
     * applicantType
     */
    USER("用户"),
    CUSTOMER_SERVICE("客服"),
    ;

    @Getter
    private String caption;

    ApplicantType(String caption) {
        this.caption = caption;
    }
}
