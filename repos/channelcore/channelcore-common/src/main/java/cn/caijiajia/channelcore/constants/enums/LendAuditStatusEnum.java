package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/11/4 16:09
 */
@Getter
@AllArgsConstructor
public enum LendAuditStatusEnum {
    AUDITED("audited", "审核通过"),
    REJECTED( "rejected", "审核失败"),
    AUDITING("auditing", "审核中"),
    ;
    private String code;
    private String desc;
}
