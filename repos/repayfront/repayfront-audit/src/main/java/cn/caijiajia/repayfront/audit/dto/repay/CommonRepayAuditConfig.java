package cn.caijiajia.repayfront.audit.dto.repay;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/3
 */
@Getter
public class CommonRepayAuditConfig {

    /**
     * 全局审核策略
     */
    private AuditPolicyMain policyMain;

    /**
     * 是否在uid白名单内
     */
    private boolean uidWhiteListContained;

    private CommonRepayAuditConfig() {
    }

    public static CommonRepayAuditConfig create(AuditPolicyMain policyMain, boolean uidWhiteListContained) {
        CommonRepayAuditConfig config = new CommonRepayAuditConfig();
        config.policyMain = policyMain;
        config.uidWhiteListContained = uidWhiteListContained;
        return config;
    }
}
