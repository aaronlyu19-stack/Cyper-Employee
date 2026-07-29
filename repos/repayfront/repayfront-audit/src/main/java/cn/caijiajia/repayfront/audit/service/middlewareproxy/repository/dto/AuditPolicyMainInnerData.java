package cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.http.util.Args;

import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
@Data
@NoArgsConstructor
public class AuditPolicyMainInnerData {

    /**
     * 审核启用状态
     */
    @NotNull(message = "enabled「审核启用状态」不能为空")
    private Boolean enabled;

    /**
     * 自动通过的等待时间间隔「单位：分钟」
     */
    @NotNull(message = "autoPassWaitInterval「自动通过的等待时间间隔」不能为空")
    private Integer passInterval;

    /**
     * 还款审核申请次数「单位：次/日」
     */
    @NotNull(message = "auditSubmitTimes「还款审核申请次数」不能为空")
    private Integer submitTimes;

    private AuditPolicyMainInnerData(Boolean enabled, Integer passInterval, Integer submitTimes) {
        this.enabled = enabled;
        this.passInterval = passInterval;
        this.submitTimes = submitTimes;
    }

    public static AuditPolicyMainInnerData init() {
        return new AuditPolicyMainInnerData(false, 30, 3);
    }

    public static AuditPolicyMainInnerData build(AuditPolicyMain auditPolicyMain) {
        AuditPolicyMainInnerData innerData = AuditPolicyMainInnerData.init();
        innerData.setEnabled(auditPolicyMain.getEnabled());
        innerData.setSubmitTimes(auditPolicyMain.getAuditSubmitTimes());
        innerData.setPassInterval(auditPolicyMain.getAutoPassWaitInterval());
        check(innerData);
        return innerData;
    }

    private static void check(AuditPolicyMainInnerData innerData) {
        Args.notNull(innerData.getEnabled(), "enabled");
        Args.notNull(innerData.getPassInterval(), "passInterval");
        Args.notNull(innerData.getSubmitTimes(), "submitTimes");
    }

    public AuditPolicyMain buildAuditPolicyMain() {
        check(this);
        AuditPolicyMain main = new AuditPolicyMain();
        main.setEnabled(enabled);
        main.setAutoPassWaitInterval(passInterval);
        main.setAuditSubmitTimes(submitTimes);
        return main;
    }
}
