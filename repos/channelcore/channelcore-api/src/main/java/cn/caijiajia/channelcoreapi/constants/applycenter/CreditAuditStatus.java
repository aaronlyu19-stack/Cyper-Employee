package cn.caijiajia.channelcoreapi.constants.applycenter;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 进件审核状态
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum CreditAuditStatus {
    /**
     * 进件检查中
     */
    CHECKING,
    /**
     * 进件审核中
     */
    AUDITING,
    /**
     * 创建用户中
     */
    SAVING,
    /**
     * 进件风险审核通过
     */
    ACCEPTED,
    /**
     * 进件风险审核拒绝
     */
    DENIED,
    /**
     * 实名认证中
     */
    AGREEMENT,
    /**
     * 实名认证拒绝
     */
    REAL_NAME_AUTH_REJECT,
    /**
     * 进件检查拒绝
     */
    CHECK_DENIED,
    /**
     * 进件检查失败
     */
    CHECK_FAIL,

    ;

    /**
     * 判断是否审核过的状态
     *
     * @param creditAuditStatus 审核状态
     * @return boolean
     */
    public static boolean approved(CreditAuditStatus creditAuditStatus) {
        return ACCEPTED.equals(creditAuditStatus) || DENIED.equals(creditAuditStatus) || REAL_NAME_AUTH_REJECT.equals(creditAuditStatus) || CHECK_DENIED.equals(creditAuditStatus) || CHECK_FAIL.equals(creditAuditStatus);
    }

    /**
     * 判断是否审核拒绝的状态
     *
     * @param creditAuditStatus 审核状态
     * @return boolean
     */
    public static boolean denied(CreditAuditStatus creditAuditStatus) {
        return DENIED.equals(creditAuditStatus) || REAL_NAME_AUTH_REJECT.equals(creditAuditStatus) || CHECK_DENIED.equals(creditAuditStatus) || CHECK_FAIL.equals(creditAuditStatus);
    }

}
