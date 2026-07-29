package cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.PositiveOrZero;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class AuditPolicyMain {

    /**
     * 审核启用状态
     */
    @NotNull(message = "enabled「审核启用状态」不能为空")
    private Boolean enabled;

    /**
     * 自动通过的等待时间间隔「单位：秒」
     */
    @PositiveOrZero(message = "自动通过的等待时间间隔不能为负数")
    @NotNull(message = "autoPassWaitInterval「自动通过的等待时间间隔」不能为空")
    private Integer autoPassWaitInterval;

    /**
     * 还款审核申请次数「单位：次/日」
     */
    @Positive(message = "还款审核申请次数必须大于0")
    @NotNull(message = "auditSubmitTimes「还款审核申请次数」不能为空")
    private Integer auditSubmitTimes;
}
