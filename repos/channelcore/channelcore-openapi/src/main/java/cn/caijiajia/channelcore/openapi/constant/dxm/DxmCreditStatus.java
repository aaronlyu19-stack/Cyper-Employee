package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/7/31 18:29
 */
@Getter
@AllArgsConstructor
public enum DxmCreditStatus {
    /**
     * 审批通过
     */
    PASS(2,"授信成功"),
    /**
     * 授信审核中
     */
    AUDITING(1,"授信中"),
    /**
     * 审批不通过
     */
    REFUSE(3,"授信失败")
    ;
    private final Integer code;
    private final String msg;
}
